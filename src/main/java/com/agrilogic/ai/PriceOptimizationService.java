package com.agrilogic.ai;

import com.agrilogic.model.Product;
import com.agrilogic.model.ProductCategory;
import com.agrilogic.model.QualityGrade;
import com.agrilogic.repository.ProductRepository;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class PriceOptimizationService {

    private static final Logger logger = LoggerFactory.getLogger(PriceOptimizationService.class);

    @Autowired
    private ProductRepository productRepository;

    @Value("${ai.services.openai.api-key}")
    private String openAiApiKey;

    @Value("${ai.services.openai.base-url}")
    private String openAiBaseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public PriceRecommendation optimizePrice(Product product, String farmerLocation) {
        try {
            // Gather market data
            MarketData marketData = gatherMarketData(product.getCategory(), farmerLocation);
            
            // Analyze product quality
            QualityAnalysis qualityAnalysis = analyzeProductQuality(product);
            
            // Get demand insights
            DemandInsights demandInsights = getDemandInsights(product.getCategory(), farmerLocation);
            
            // Generate AI-powered price recommendation
            return generatePriceRecommendation(product, marketData, qualityAnalysis, demandInsights);
            
        } catch (Exception e) {
            logger.error("Error optimizing price for product: " + product.getId(), e);
            return createFallbackRecommendation(product);
        }
    }

    private MarketData gatherMarketData(ProductCategory category, String location) {
        List<Product> similarProducts = productRepository.findAvailableProductsByCategoryAndCity(category, location);
        
        if (similarProducts.isEmpty()) {
            // Expand search to state/region level
            similarProducts = productRepository.findByCategory(category);
        }

        List<BigDecimal> prices = similarProducts.stream()
                .map(Product::getPricePerUnit)
                .sorted()
                .toList();

        if (prices.isEmpty()) {
            return new MarketData(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
        }

        BigDecimal minPrice = prices.get(0);
        BigDecimal maxPrice = prices.get(prices.size() - 1);
        BigDecimal avgPrice = prices.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(prices.size()), 2, RoundingMode.HALF_UP);

        return new MarketData(minPrice, maxPrice, avgPrice, prices.size());
    }

    private QualityAnalysis analyzeProductQuality(Product product) {
        double qualityMultiplier = 1.0;
        String qualityNotes = "Standard quality assessment";

        // AI quality score impact
        if (product.getAiQualityScore() != null) {
            double score = product.getAiQualityScore().doubleValue();
            if (score >= 9.0) {
                qualityMultiplier = 1.25;
                qualityNotes = "Premium quality with AI assessment score: " + score;
            } else if (score >= 7.0) {
                qualityMultiplier = 1.15;
                qualityNotes = "High quality with AI assessment score: " + score;
            } else if (score >= 5.0) {
                qualityMultiplier = 1.0;
                qualityNotes = "Good quality with AI assessment score: " + score;
            } else {
                qualityMultiplier = 0.85;
                qualityNotes = "Below average quality with AI assessment score: " + score;
            }
        }

        // Quality grade impact
        if (product.getQualityGrade() != null) {
            switch (product.getQualityGrade()) {
                case PREMIUM, EXPORT_QUALITY -> qualityMultiplier *= 1.3;
                case GRADE_A -> qualityMultiplier *= 1.15;
                case GRADE_B -> qualityMultiplier *= 1.0;
                case GRADE_C -> qualityMultiplier *= 0.9;
                case STANDARD -> qualityMultiplier *= 0.95;
            }
        }

        // Organic certification premium
        if (Boolean.TRUE.equals(product.getOrganicCertified())) {
            qualityMultiplier *= 1.2;
            qualityNotes += " (Organic certified)";
        }

        // Freshness impact
        long daysUntilExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), product.getExpiryDate());
        if (daysUntilExpiry > 7) {
            qualityMultiplier *= 1.05;
        } else if (daysUntilExpiry <= 3) {
            qualityMultiplier *= 0.8;
            qualityNotes += " (Expiring soon)";
        }

        return new QualityAnalysis(qualityMultiplier, qualityNotes);
    }

    private DemandInsights getDemandInsights(ProductCategory category, String location) {
        // This would integrate with the demand forecasting service
        // For now, providing simplified logic
        
        double demandMultiplier = 1.0;
        String demandNotes = "Normal demand levels";

        // Seasonal adjustments (simplified)
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        
        switch (category) {
            case VEGETABLES -> {
                if (month >= 10 && month <= 12) { // Festival season
                    demandMultiplier = 1.15;
                    demandNotes = "High demand during festival season";
                }
            }
            case FRUITS -> {
                if (month >= 4 && month <= 6) { // Summer season
                    demandMultiplier = 1.25;
                    demandNotes = "Peak demand during summer";
                }
            }
            case HERBS, SPICES -> {
                demandMultiplier = 1.1; // Generally stable demand
                demandNotes = "Consistent demand for herbs and spices";
            }
        }

        // Weekend effect
        if (now.getDayOfWeek().getValue() >= 6) {
            demandMultiplier *= 1.05;
            demandNotes += " (Weekend demand boost)";
        }

        return new DemandInsights(demandMultiplier, demandNotes);
    }

    private PriceRecommendation generatePriceRecommendation(Product product, MarketData marketData, 
                                                          QualityAnalysis qualityAnalysis, 
                                                          DemandInsights demandInsights) throws IOException {
        
        String prompt = buildPricingPrompt(product, marketData, qualityAnalysis, demandInsights);
        String aiResponse = callOpenAIForPricing(prompt);
        
        return parsePricingResponse(aiResponse, product, marketData, qualityAnalysis, demandInsights);
    }

    private String buildPricingPrompt(Product product, MarketData marketData, 
                                    QualityAnalysis qualityAnalysis, DemandInsights demandInsights) {
        return String.format("""
            Please provide price recommendations for the following agricultural product:
            
            PRODUCT DETAILS:
            - Category: %s
            - Name: %s
            - Current Price: ₹%.2f per %s
            - Available Quantity: %.2f %s
            - Quality Grade: %s
            - Organic Certified: %s
            - Harvest Date: %s
            - Expiry Date: %s
            
            MARKET DATA:
            - Market Price Range: ₹%.2f - ₹%.2f
            - Average Market Price: ₹%.2f
            - Number of similar products: %d
            
            QUALITY ANALYSIS:
            - Quality Multiplier: %.2f
            - Notes: %s
            
            DEMAND INSIGHTS:
            - Demand Multiplier: %.2f
            - Notes: %s
            
            Please provide pricing recommendations in this JSON format:
            {
                "recommended_price": <optimal price per unit>,
                "price_range": {
                    "minimum": <minimum acceptable price>,
                    "maximum": <maximum competitive price>
                },
                "confidence_level": <0-100>,
                "pricing_strategy": "<PREMIUM|COMPETITIVE|DISCOUNT|MARKET_BASED>",
                "justification": "<explanation of pricing decision>",
                "market_position": "<ABOVE_MARKET|AT_MARKET|BELOW_MARKET>",
                "recommendations": [
                    "<actionable pricing recommendations>"
                ]
            }
            
            Consider:
            - Fair pricing for both farmer and buyer
            - Quality and freshness factors
            - Market competition
            - Demand-supply dynamics
            - Seasonal factors
            """, 
            product.getCategory().getDisplayName(),
            product.getName(),
            product.getPricePerUnit().doubleValue(),
            product.getUnit().getDisplayName(),
            product.getAvailableQuantity().doubleValue(),
            product.getUnit().getDisplayName(),
            product.getQualityGrade() != null ? product.getQualityGrade().getDisplayName() : "Not specified",
            product.getOrganicCertified() ? "Yes" : "No",
            product.getHarvestDate(),
            product.getExpiryDate(),
            marketData.getMinPrice().doubleValue(),
            marketData.getMaxPrice().doubleValue(),
            marketData.getAvgPrice().doubleValue(),
            marketData.getSampleSize(),
            qualityAnalysis.getMultiplier(),
            qualityAnalysis.getNotes(),
            demandInsights.getMultiplier(),
            demandInsights.getNotes()
        );
    }

    private String callOpenAIForPricing(String prompt) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost request = new HttpPost(openAiBaseUrl + "/chat/completions");
        
        request.setHeader("Authorization", "Bearer " + openAiApiKey);
        request.setHeader("Content-Type", "application/json");
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-4");
        requestBody.put("max_tokens", 800);
        
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        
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

    private PriceRecommendation parsePricingResponse(String response, Product product, 
                                                   MarketData marketData, QualityAnalysis qualityAnalysis, 
                                                   DemandInsights demandInsights) {
        try {
            int startIndex = response.indexOf("{");
            int endIndex = response.lastIndexOf("}") + 1;
            
            if (startIndex == -1 || endIndex == 0) {
                throw new IllegalArgumentException("No JSON found in response");
            }
            
            String jsonResponse = response.substring(startIndex, endIndex);
            JsonNode result = objectMapper.readTree(jsonResponse);
            
            BigDecimal recommendedPrice = new BigDecimal(result.get("recommended_price").asText());
            
            JsonNode priceRangeNode = result.get("price_range");
            BigDecimal minPrice = new BigDecimal(priceRangeNode.get("minimum").asText());
            BigDecimal maxPrice = new BigDecimal(priceRangeNode.get("maximum").asText());
            
            String justification = result.get("justification").asText();
            String pricingStrategy = result.get("pricing_strategy").asText();
            
            return new PriceRecommendation(
                recommendedPrice, minPrice, maxPrice, justification, pricingStrategy,
                product.getPricePerUnit(), marketData.getAvgPrice()
            );
            
        } catch (Exception e) {
            logger.error("Error parsing pricing response", e);
            return createFallbackRecommendation(product);
        }
    }

    private PriceRecommendation createFallbackRecommendation(Product product) {
        // Simple fallback calculation
        BigDecimal currentPrice = product.getPricePerUnit();
        BigDecimal adjustedPrice = currentPrice.multiply(BigDecimal.valueOf(1.05)); // 5% increase
        
        return new PriceRecommendation(
            adjustedPrice,
            currentPrice.multiply(BigDecimal.valueOf(0.9)),
            currentPrice.multiply(BigDecimal.valueOf(1.2)),
            "Basic price recommendation due to AI service unavailability",
            "MARKET_BASED",
            currentPrice,
            currentPrice
        );
    }

    // Data classes
    public static class MarketData {
        private final BigDecimal minPrice;
        private final BigDecimal maxPrice;
        private final BigDecimal avgPrice;
        private final int sampleSize;

        public MarketData(BigDecimal minPrice, BigDecimal maxPrice, BigDecimal avgPrice, int sampleSize) {
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            this.avgPrice = avgPrice;
            this.sampleSize = sampleSize;
        }

        public BigDecimal getMinPrice() { return minPrice; }
        public BigDecimal getMaxPrice() { return maxPrice; }
        public BigDecimal getAvgPrice() { return avgPrice; }
        public int getSampleSize() { return sampleSize; }
    }

    public static class QualityAnalysis {
        private final double multiplier;
        private final String notes;

        public QualityAnalysis(double multiplier, String notes) {
            this.multiplier = multiplier;
            this.notes = notes;
        }

        public double getMultiplier() { return multiplier; }
        public String getNotes() { return notes; }
    }

    public static class DemandInsights {
        private final double multiplier;
        private final String notes;

        public DemandInsights(double multiplier, String notes) {
            this.multiplier = multiplier;
            this.notes = notes;
        }

        public double getMultiplier() { return multiplier; }
        public String getNotes() { return notes; }
    }

    public static class PriceRecommendation {
        private final BigDecimal recommendedPrice;
        private final BigDecimal minPrice;
        private final BigDecimal maxPrice;
        private final String justification;
        private final String pricingStrategy;
        private final BigDecimal currentPrice;
        private final BigDecimal marketAverage;

        public PriceRecommendation(BigDecimal recommendedPrice, BigDecimal minPrice, BigDecimal maxPrice,
                                 String justification, String pricingStrategy, 
                                 BigDecimal currentPrice, BigDecimal marketAverage) {
            this.recommendedPrice = recommendedPrice;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            this.justification = justification;
            this.pricingStrategy = pricingStrategy;
            this.currentPrice = currentPrice;
            this.marketAverage = marketAverage;
        }

        public BigDecimal getRecommendedPrice() { return recommendedPrice; }
        public BigDecimal getMinPrice() { return minPrice; }
        public BigDecimal getMaxPrice() { return maxPrice; }
        public String getJustification() { return justification; }
        public String getPricingStrategy() { return pricingStrategy; }
        public BigDecimal getCurrentPrice() { return currentPrice; }
        public BigDecimal getMarketAverage() { return marketAverage; }

        public BigDecimal getPriceDifference() {
            return recommendedPrice.subtract(currentPrice);
        }

        public double getPriceChangePercentage() {
            if (currentPrice.compareTo(BigDecimal.ZERO) == 0) return 0;
            return getPriceDifference()
                    .divide(currentPrice, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }
    }
}