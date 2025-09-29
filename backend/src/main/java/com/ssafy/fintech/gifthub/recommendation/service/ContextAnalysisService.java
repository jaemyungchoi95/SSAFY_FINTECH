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
            // 아침시간 - 모닝커피 & 가벼운 디저트
            weights.put("아메리카노", 1.8);
            weights.put("카페라떼", 1.6);
            weights.put("커피", 1.5);
            weights.put("베이글", 1.4);
            weights.put("케이크", 1.2);
        } else if (hour >= 11 && hour < 15) {
            // 점심시간 - 브런치 & 세트메뉴
            weights.put("세트", 1.5);
            weights.put("아메리카노", 1.4);
            weights.put("베이글", 1.3);
            weights.put("편의점", 1.2);
            weights.put("커피", 1.3);
        } else if (hour >= 15 && hour < 18) {
            // 오후시간 - 디저트 타임
            weights.put("프라푸치노", 1.6);
            weights.put("케이크", 1.5);
            weights.put("디저트", 1.4);
            weights.put("라떼", 1.3);
            weights.put("아이스크림", 1.4);
        } else if (hour >= 18 && hour < 21) {
            // 저녁시간 - 가벼운 음료
            weights.put("아이스", 1.4);
            weights.put("음료", 1.3);
            weights.put("편의점", 1.3);
            weights.put("세트", 1.2);
        } else {
            // 밤/야식시간 - 시원한 음료
            weights.put("아이스", 1.5);
            weights.put("아이스크림", 1.6);
            weights.put("편의점", 1.4);
            weights.put("초콜릿", 1.3);
        }

        return weights;
    }

    public Map<String, Double> getWeatherBasedWeights(String weather) {
        Map<String, Double> weights = new HashMap<>();

        if (weather == null) return weights;

        switch (weather.toLowerCase()) {
            case "rain":
            case "비":
                // 비오는 날 - 따뜻한 음료
                weights.put("핫", 1.5);
                weights.put("따뜻한", 1.4);
                weights.put("아메리카노", 1.3);
                weights.put("라떼", 1.4);
                weights.put("초콜릿", 1.3);
                break;
            case "hot":
            case "더위":
            case "sunny":
                // 더운 날 - 시원한 음료/디저트
                weights.put("아이스", 1.6);
                weights.put("프라푸치노", 1.5);
                weights.put("아이스크림", 1.5);
                weights.put("피지오", 1.4);
                weights.put("블랙", 1.3);
                break;
            case "cold":
            case "추위":
                // 추운 날 - 따뜻한 음료
                weights.put("핫", 1.5);
                weights.put("따뜻한", 1.4);
                weights.put("초콜릿", 1.4);
                weights.put("카페라떼", 1.3);
                weights.put("말차", 1.2);
                break;
            default:
                // 일반적인 날씨 - 균형잡힌 추천
                weights.put("아메리카노", 1.2);
                weights.put("케이크", 1.1);
                break;
        }

        return weights;
    }

    public Map<String, Double> getGenderBasedWeights(String gender) {
        Map<String, Double> weights = new HashMap<>();

        if (gender == null) return weights;

        if ("female".equalsIgnoreCase(gender) || "여성".equals(gender)) {
            // 여성 - 달콤한 음료/디저트 선호
            weights.put("케이크", 1.4);
            weights.put("딸기", 1.3);
            weights.put("프라푸치노", 1.3);
            weights.put("라떼", 1.2);
            weights.put("디저트", 1.2);
            weights.put("말차", 1.2);
            weights.put("아이스크림", 1.2);
        } else if ("male".equalsIgnoreCase(gender) || "남성".equals(gender)) {
            // 남성 - 단순한 커피/편의점 선호
            weights.put("아메리카노", 1.3);
            weights.put("커피", 1.2);
            weights.put("편의점", 1.3);
            weights.put("세트", 1.2);
            weights.put("베이글", 1.1);
        }

        return weights;
    }
}