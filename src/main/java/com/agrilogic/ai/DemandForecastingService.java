package com.agrilogic.ai;

import com.agrilogic.model.DemandRequest;
import com.agrilogic.model.Order;
import com.agrilogic.model.ProductCategory;
import com.agrilogic.repository.DemandRequestRepository;
import com.agrilogic.repository.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DemandForecastingService {

    private static final Logger logger = LoggerFactory.getLogger(DemandForecastingService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DemandRequestRepository demandRequestRepository;

    @Value("${ai.services.openai.api-key}")
    private String openAiApiKey;

    @Value("${ai.services.openai.base-url}")
    private String openAiBaseUrl;

    @Value("${ai.services.weather.api-key}")
    private String weatherApiKey;

    @Value("${ai.services.weather.base-url}")
    private String weatherBaseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DemandForecast generateDemandForecast(ProductCategory category, String city, int forecastDays) {
        try {
            // Gather historical data
            HistoricalData historicalData = gatherHistoricalData(category, city);
            
            // Get weather forecast
            WeatherData weatherData = getWeatherForecast(city, forecastDays);
            
            // Get local events and festivals (simplified)
            List<String> upcomingEvents = getUpcomingEvents(city, forecastDays);
            
            // Use AI to generate forecast
            return generateAIForecast(category, city, historicalData, weatherData, upcomingEvents, forecastDays);
            
        } catch (Exception e) {
            logger.error("Error generating demand forecast", e);
            return new DemandForecast(category, city, new HashMap<>(), 
                "Unable to generate forecast due to technical error");
        }
    }

    private HistoricalData gatherHistoricalData(ProductCategory category, String city) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        LocalDateTime today = LocalDateTime.now();

        // Get historical orders
        List<Order> historicalOrders = orderRepository.findByCreatedAtBetween(thirtyDaysAgo, today);
        
        // Get historical demand requests
        List<DemandRequest> historicalDemands = demandRequestRepository.findByRequiredDateRange(
            thirtyDaysAgo.toLocalDate(), today.toLocalDate());

        // Analyze patterns
        Map<String, BigDecimal> dailyDemand = new HashMap<>();
        Map<String, Integer> orderCounts = new HashMap<>();
        
        for (Order order : historicalOrders) {
            String dateKey = order.getCreatedAt().toLocalDate().toString();
            BigDecimal amount = order.getTotalAmount();
            dailyDemand.merge(dateKey, amount, BigDecimal::add);
            orderCounts.merge(dateKey, 1, Integer::sum);
        }

        return new HistoricalData(dailyDemand, orderCounts, historicalOrders.size(), historicalDemands.size());
    }

    private WeatherData getWeatherForecast(String city, int days) {
        try {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            String url = String.format("%s/forecast?q=%s&appid=%s&units=metric&cnt=%d", 
                weatherBaseUrl, city, weatherApiKey, days);
            
            HttpGet request = new HttpGet(url);
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                HttpEntity entity = response.getEntity();
                String responseBody = EntityUtils.toString(entity);
                
                JsonNode weatherJson = objectMapper.readTree(responseBody);
                
                List<String> forecasts = new ArrayList<>();
                JsonNode list = weatherJson.get("list");
                if (list != null && list.isArray()) {
                    for (JsonNode day : list) {
                        JsonNode weather = day.get("weather").get(0);
                        String description = weather.get("description").asText();
                        double temp = day.get("main").get("temp").asDouble();
                        forecasts.add(String.format("%.1f°C, %s", temp, description));
                    }
                }
                
                return new WeatherData(forecasts);
            }
        } catch (Exception e) {
            logger.error("Error fetching weather data", e);
            return new WeatherData(List.of("Weather data unavailable"));
        }
    }

    private List<String> getUpcomingEvents(String city, int days) {
        // In a real implementation, this would integrate with local event APIs
        // For now, return some common Indian festivals and events
        List<String> events = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        // Add some sample events based on date ranges
        if (today.getMonthValue() == 10 || today.getMonthValue() == 11) {
            events.add("Diwali festival season - increased demand for fresh produce");
        }
        if (today.getMonthValue() == 3 || today.getMonthValue() == 4) {
            events.add("Holi festival - increased demand for sweets ingredients");
        }
        if (today.getDayOfWeek().getValue() >= 6) {
            events.add("Weekend - increased restaurant demand");
        }
        
        return events;
    }

    private DemandForecast generateAIForecast(ProductCategory category, String city, 
                                            HistoricalData historicalData, WeatherData weatherData, 
                                            List<String> events, int forecastDays) throws IOException {
        
        String prompt = buildForecastingPrompt(category, city, historicalData, weatherData, events, forecastDays);
        String aiResponse = callOpenAIForForecasting(prompt);
        
        return parseForecastResponse(aiResponse, category, city);
    }

    private String buildForecastingPrompt(ProductCategory category, String city, 
                                        HistoricalData historicalData, WeatherData weatherData, 
                                        List<String> events, int forecastDays) {
        return String.format("""
            Please analyze the demand forecast for %s in %s for the next %d days based on the following data:
            
            HISTORICAL DATA (last 30 days):
            - Total orders: %d
            - Total demand requests: %d
            - Average daily orders: %.2f
            
            WEATHER FORECAST:
            %s
            
            UPCOMING EVENTS:
            %s
            
            Please provide a demand forecast in this JSON format:
            {
                "overall_trend": "<INCREASING|STABLE|DECREASING>",
                "confidence_level": <number 0-100>,
                "daily_forecasts": {
                    "day_1": {
                        "demand_level": "<LOW|MEDIUM|HIGH|VERY_HIGH>",
                        "estimated_quantity": <number>,
                        "price_trend": "<UP|STABLE|DOWN>",
                        "factors": ["<list of influencing factors>"]
                    },
                    "day_2": { ... },
                    ...
                },
                "recommendations": [
                    "<actionable recommendations for farmers and buyers>"
                ],
                "key_insights": "<summary of key insights>"
            }
            
            Consider factors like:
            - Seasonal patterns for %s
            - Weather impact on demand and supply
            - Local festivals and events
            - Day of week patterns
            - Historical trends
            """, 
            category.getDisplayName(), city, forecastDays,
            historicalData.getTotalOrders(), historicalData.getTotalDemandRequests(),
            historicalData.getAverageDailyOrders(),
            String.join(", ", weatherData.getForecasts()),
            String.join(", ", events),
            category.getDisplayName()
        );
    }

    private String callOpenAIForForecasting(String prompt) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost request = new HttpPost(openAiBaseUrl + "/chat/completions");
        
        request.setHeader("Authorization", "Bearer " + openAiApiKey);
        request.setHeader("Content-Type", "application/json");
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-4");
        requestBody.put("max_tokens", 1000);
        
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

    private DemandForecast parseForecastResponse(String response, ProductCategory category, String city) {
        try {
            int startIndex = response.indexOf("{");
            int endIndex = response.lastIndexOf("}") + 1;
            
            if (startIndex == -1 || endIndex == 0) {
                throw new IllegalArgumentException("No JSON found in response");
            }
            
            String jsonResponse = response.substring(startIndex, endIndex);
            JsonNode result = objectMapper.readTree(jsonResponse);
            
            Map<String, DayForecast> dailyForecasts = new HashMap<>();
            JsonNode dailyForecastsNode = result.get("daily_forecasts");
            
            if (dailyForecastsNode != null) {
                dailyForecastsNode.fields().forEachRemaining(entry -> {
                    JsonNode dayData = entry.getValue();
                    DayForecast dayForecast = new DayForecast(
                        dayData.get("demand_level").asText(),
                        dayData.get("estimated_quantity").asDouble(),
                        dayData.get("price_trend").asText(),
                        extractStringList(dayData.get("factors"))
                    );
                    dailyForecasts.put(entry.getKey(), dayForecast);
                });
            }
            
            String keyInsights = result.has("key_insights") ? result.get("key_insights").asText() : 
                "AI-generated forecast based on historical data and external factors";
            
            return new DemandForecast(category, city, dailyForecasts, keyInsights);
            
        } catch (Exception e) {
            logger.error("Error parsing forecast response", e);
            return new DemandForecast(category, city, new HashMap<>(), 
                "Forecast generated with limited data: " + response.substring(0, Math.min(200, response.length())));
        }
    }

    private List<String> extractStringList(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                result.add(item.asText());
            }
        }
        return result;
    }

    // Data classes
    public static class HistoricalData {
        private final Map<String, BigDecimal> dailyDemand;
        private final Map<String, Integer> orderCounts;
        private final int totalOrders;
        private final int totalDemandRequests;

        public HistoricalData(Map<String, BigDecimal> dailyDemand, Map<String, Integer> orderCounts, 
                            int totalOrders, int totalDemandRequests) {
            this.dailyDemand = dailyDemand;
            this.orderCounts = orderCounts;
            this.totalOrders = totalOrders;
            this.totalDemandRequests = totalDemandRequests;
        }

        public int getTotalOrders() { return totalOrders; }
        public int getTotalDemandRequests() { return totalDemandRequests; }
        public double getAverageDailyOrders() { 
            return orderCounts.isEmpty() ? 0 : totalOrders / 30.0; 
        }
    }

    public static class WeatherData {
        private final List<String> forecasts;

        public WeatherData(List<String> forecasts) {
            this.forecasts = forecasts;
        }

        public List<String> getForecasts() { return forecasts; }
    }

    public static class DemandForecast {
        private final ProductCategory category;
        private final String city;
        private final Map<String, DayForecast> dailyForecasts;
        private final String keyInsights;

        public DemandForecast(ProductCategory category, String city, 
                            Map<String, DayForecast> dailyForecasts, String keyInsights) {
            this.category = category;
            this.city = city;
            this.dailyForecasts = dailyForecasts;
            this.keyInsights = keyInsights;
        }

        public ProductCategory getCategory() { return category; }
        public String getCity() { return city; }
        public Map<String, DayForecast> getDailyForecasts() { return dailyForecasts; }
        public String getKeyInsights() { return keyInsights; }
    }

    public static class DayForecast {
        private final String demandLevel;
        private final double estimatedQuantity;
        private final String priceTrend;
        private final List<String> factors;

        public DayForecast(String demandLevel, double estimatedQuantity, 
                          String priceTrend, List<String> factors) {
            this.demandLevel = demandLevel;
            this.estimatedQuantity = estimatedQuantity;
            this.priceTrend = priceTrend;
            this.factors = factors;
        }

        public String getDemandLevel() { return demandLevel; }
        public double getEstimatedQuantity() { return estimatedQuantity; }
        public String getPriceTrend() { return priceTrend; }
        public List<String> getFactors() { return factors; }
    }
}