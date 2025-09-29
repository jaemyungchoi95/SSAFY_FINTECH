package com.ssafy.fintech.gifthub.weather.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherService {

    private final WebClient.Builder webClientBuilder;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;

    @Value("${weather.default.location}")
    private String defaultLocation;

    public String getCurrentWeather(String location) {
        if (location == null || location.isEmpty()) {
            location = defaultLocation;
        }

        String cacheKey = "weather:" + location;
        String cachedWeather = (String) redisTemplate.opsForValue().get(cacheKey);

        if (cachedWeather != null) {
            log.debug("Using cached weather for location: {}", location);
            return cachedWeather;
        }

        try {
            String weather = fetchWeatherFromAPI(location);

            // 30분간 캐싱
            redisTemplate.opsForValue().set(cacheKey, weather, Duration.ofMinutes(30));

            log.info("Fetched weather for location {}: {}", location, weather);
            return weather;
        } catch (Exception e) {
            log.error("Failed to fetch weather for location: {}", location, e);
            return getDefaultWeather();
        }
    }

    @SuppressWarnings("unchecked")
    private String fetchWeatherFromAPI(String location) {
        if ("default".equals(apiKey)) {
            // API 키가 설정되지 않은 경우 기본 날씨 반환
            return getDefaultWeatherByLocation(location);
        }

        WebClient webClient = webClientBuilder.build();

        Map<String, Object> response = webClient.get()
                .uri(apiUrl + "/weather?q={location}&appid={apiKey}&units=metric", location, apiKey)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response != null && response.containsKey("weather")) {
            var weatherArray = (java.util.List<Map<String, Object>>) response.get("weather");
            if (!weatherArray.isEmpty()) {
                String main = (String) weatherArray.getFirst().get("main");
                return mapWeatherCondition(main);
            }
        }

        return getDefaultWeather();
    }

    private String mapWeatherCondition(String condition) {
        if (condition == null) return "sunny";

        return switch (condition.toLowerCase()) {
            case "rain", "drizzle", "thunderstorm" -> "rainy";
            case "clouds" -> "cloudy";
            case "snow" -> "snowy";
            case "mist", "fog", "haze" -> "cloudy";
            default -> "sunny";
        };
    }

    private String getDefaultWeatherByLocation(String location) {
        // 지역별 기본 날씨 (실제로는 더 정교한 로직 필요)
        return switch (location.toLowerCase()) {
            case "seoul", "서울" -> "cloudy";
            case "busan", "부산" -> "sunny";
            case "jeju", "제주" -> "rainy";
            default -> "sunny";
        };
    }

    private String getDefaultWeather() {
        return "sunny";
    }
}