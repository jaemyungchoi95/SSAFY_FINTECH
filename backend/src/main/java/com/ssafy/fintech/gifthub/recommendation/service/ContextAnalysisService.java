package com.ssafy.fintech.gifthub.recommendation.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ContextAnalysisService {

    public Map<String, Double> getTimeBasedWeights(Integer hour) {
        Map<String, Double> weights = new HashMap<>();

        if (hour == null) {
            hour = LocalDateTime.now().getHour();
        }

        if (hour >= 6 && hour < 10) {
            weights.put("커피", 1.5);
            weights.put("베이커리", 1.3);
            weights.put("샌드위치", 1.2);
        } else if (hour >= 11 && hour < 15) {
            weights.put("한식", 1.4);
            weights.put("중식", 1.3);
            weights.put("양식", 1.3);
            weights.put("일식", 1.2);
        } else if (hour >= 15 && hour < 18) {
            weights.put("커피", 1.3);
            weights.put("디저트", 1.4);
            weights.put("음료", 1.2);
        } else {
            weights.put("치킨", 1.4);
            weights.put("피자", 1.3);
            weights.put("야식", 1.5);
        }

        return weights;
    }

    public Map<String, Double> getWeatherBasedWeights(String weather) {
        Map<String, Double> weights = new HashMap<>();

        if (weather == null) return weights;

        switch (weather.toLowerCase()) {
            case "rain":
            case "비":
                weights.put("따뜻한", 1.3);
                weights.put("커피", 1.2);
                weights.put("차", 1.4);
                break;
            case "hot":
            case "더위":
                weights.put("차가운", 1.4);
                weights.put("아이스크림", 1.5);
                weights.put("음료", 1.3);
                break;
            case "cold":
            case "추위":
                weights.put("따뜻한", 1.4);
                weights.put("국물", 1.3);
                weights.put("찌개", 1.2);
                break;
        }

        return weights;
    }

    public Map<String, Double> getGenderBasedWeights(String gender) {
        Map<String, Double> weights = new HashMap<>();

        if (gender == null) return weights;

        if ("female".equalsIgnoreCase(gender) || "여성".equals(gender)) {
            weights.put("디저트", 1.2);
            weights.put("샐러드", 1.3);
            weights.put("음료", 1.2);
        } else if ("male".equalsIgnoreCase(gender) || "남성".equals(gender)) {
            weights.put("치킨", 1.2);
            weights.put("피자", 1.2);
            weights.put("고기", 1.3);
        }

        return weights;
    }
}