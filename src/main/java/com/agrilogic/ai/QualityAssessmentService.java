package com.agrilogic.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QualityAssessmentService {

    private static final Logger logger = LoggerFactory.getLogger(QualityAssessmentService.class);
    
    @Value("${ai.services.openai.api-key}")
    private String openAiApiKey;
    
    @Value("${ai.services.openai.base-url}")
    private String openAiBaseUrl;
    
    @Value("${ai.services.openai.model}")
    private String model;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QualityAssessmentResult assessProductQuality(List<String> imageUrls, String productCategory, String productName) {
        try {
            String prompt = buildQualityAssessmentPrompt(productCategory, productName);
            String response = callOpenAIVisionAPI(imageUrls, prompt);
            return parseQualityAssessmentResponse(response);
        } catch (Exception e) {
            logger.error("Error assessing product quality", e);
            return new QualityAssessmentResult(
                new BigDecimal("3.0"), 
                "Unable to assess quality due to technical error", 
                "STANDARD",
                false
            );
        }
    }

    private String buildQualityAssessmentPrompt(String productCategory, String productName) {
        return String.format("""
            Please analyze the quality of this %s (%s) based on the provided images. 
            
            Evaluate the following aspects:
            1. Visual appearance and color
            2. Size and shape consistency
            3. Signs of damage, decay, or disease
            4. Ripeness level (if applicable)
            5. Overall freshness
            
            Provide your assessment in this exact JSON format:
            {
                "quality_score": <number between 1-10>,
                "quality_grade": "<PREMIUM|GRADE_A|GRADE_B|GRADE_C|STANDARD>",
                "assessment_notes": "<detailed explanation>",
                "export_quality": <true|false>,
                "freshness_days": <estimated days of freshness>,
                "defects": ["<list of any defects found>"]
            }
            
            Quality Score Guidelines:
            - 9-10: Premium quality, perfect appearance, export grade
            - 7-8: Grade A, very good quality with minor imperfections
            - 5-6: Grade B, good quality suitable for local markets
            - 3-4: Grade C, acceptable quality with some defects
            - 1-2: Poor quality, significant defects
            """, productCategory, productName);
    }

    private String callOpenAIVisionAPI(List<String> imageUrls, String prompt) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost request = new HttpPost(openAiBaseUrl + "/chat/completions");
        
        request.setHeader("Authorization", "Bearer " + openAiApiKey);
        request.setHeader("Content-Type", "application/json");
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("max_tokens", 500);
        
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        
        List<Map<String, Object>> content = new java.util.ArrayList<>();
        
        // Add text prompt
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", prompt);
        content.add(textContent);
        
        // Add images
        for (String imageUrl : imageUrls) {
            Map<String, Object> imageContent = new HashMap<>();
            imageContent.put("type", "image_url");
            Map<String, String> imageUrlMap = new HashMap<>();
            imageUrlMap.put("url", imageUrl);
            imageContent.put("image_url", imageUrlMap);
            content.add(imageContent);
        }
        
        message.put("content", content);
        requestBody.put("messages", List.of(message));
        
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        request.setEntity(new StringEntity(jsonBody));
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            HttpEntity entity = response.getEntity();
            String responseBody = EntityUtils.toString(entity);
            
            JsonNode jsonResponse = objectMapper.readTree(responseBody);
            JsonNode choices = jsonResponse.get("choices");
            if (choices != null && choices.size() > 0) {
                JsonNode message2 = choices.get(0).get("message");
                if (message2 != null) {
                    return message2.get("content").asText();
                }
            }
            
            throw new IOException("Unexpected response format from OpenAI API");
        }
    }
    
    private QualityAssessmentResult parseQualityAssessmentResponse(String response) {
        try {
            // Extract JSON from response
            int startIndex = response.indexOf("{");
            int endIndex = response.lastIndexOf("}") + 1;
            
            if (startIndex == -1 || endIndex == 0) {
                throw new IllegalArgumentException("No JSON found in response");
            }
            
            String jsonResponse = response.substring(startIndex, endIndex);
            JsonNode result = objectMapper.readTree(jsonResponse);
            
            BigDecimal qualityScore = new BigDecimal(result.get("quality_score").asText());
            String qualityGrade = result.get("quality_grade").asText();
            String assessmentNotes = result.get("assessment_notes").asText();
            boolean exportQuality = result.get("export_quality").asBoolean();
            
            return new QualityAssessmentResult(qualityScore, assessmentNotes, qualityGrade, exportQuality);
            
        } catch (Exception e) {
            logger.error("Error parsing quality assessment response", e);
            return new QualityAssessmentResult(
                new BigDecimal("3.0"), 
                "Quality assessment completed with limited information: " + response, 
                "STANDARD",
                false
            );
        }
    }

    public static class QualityAssessmentResult {
        private final BigDecimal qualityScore;
        private final String assessmentNotes;
        private final String qualityGrade;
        private final boolean exportQuality;

        public QualityAssessmentResult(BigDecimal qualityScore, String assessmentNotes, 
                                     String qualityGrade, boolean exportQuality) {
            this.qualityScore = qualityScore;
            this.assessmentNotes = assessmentNotes;
            this.qualityGrade = qualityGrade;
            this.exportQuality = exportQuality;
        }

        public BigDecimal getQualityScore() {
            return qualityScore;
        }

        public String getAssessmentNotes() {
            return assessmentNotes;
        }

        public String getQualityGrade() {
            return qualityGrade;
        }

        public boolean isExportQuality() {
            return exportQuality;
        }
    }
}