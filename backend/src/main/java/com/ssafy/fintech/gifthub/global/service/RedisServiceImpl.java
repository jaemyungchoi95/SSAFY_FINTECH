package com.ssafy.fintech.gifthub.global.service;

import com.ssafy.fintech.gifthub.global.dto.PriceInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void savePriceInfo(LocalDate date, PriceInfo priceInfo) {
        ValueOperations<String, Object> valueOperations = redisTemplate.opsForValue();
        String key = "today_price_info:" + date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        valueOperations.set(key, priceInfo);
    }

    @Override
    public PriceInfo getPriceInfo(LocalDate date) {
        ValueOperations<String, Object> valueOperations = redisTemplate.opsForValue();
        String key = "today_price_info:" + date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        return (PriceInfo) valueOperations.get(key);
    }
}
