package com.ssafy.fintech.gifthub.global.service;

import com.ssafy.fintech.gifthub.global.dto.PriceInfo;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public PriceInfo getPriceInfo(String brand, String menu, LocalDate date) {
        ValueOperations<String, Object> valueOperations = redisTemplate.opsForValue();
        String key = "price:" + brand + ":" + menu + ":" + date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        return (PriceInfo) valueOperations.get(key);
    }

    @Override
    public void addPriceInfo(String brand, String menu, int additionalPrice) {
        LocalDate today = LocalDate.now();
        PriceInfo priceInfo = getPriceInfo(brand, menu, today);
        if (priceInfo == null) {
            priceInfo = PriceInfo.create();
            savePriceInfo(brand, menu, today, priceInfo);
        }
        priceInfo.addPrice(additionalPrice);
        savePriceInfo(brand, menu, today, priceInfo);
    }

    private void savePriceInfo(String brand, String menu, LocalDate date, PriceInfo priceInfo) {
        ValueOperations<String, Object> valueOperations = redisTemplate.opsForValue();
        String key = "price:" + brand + ":" + menu + ":" + date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        valueOperations.set(key, priceInfo);
    }
}
