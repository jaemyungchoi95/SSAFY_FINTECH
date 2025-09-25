package com.ssafy.fintech.gifthub.global.service;

import com.ssafy.fintech.gifthub.global.dto.PriceInfo;

import java.time.LocalDate;

public interface RedisService {
    PriceInfo getPriceInfo(String brand, String menu, LocalDate date);
    void addPriceInfo(String brand, String menu, int additionalPrice);
}
