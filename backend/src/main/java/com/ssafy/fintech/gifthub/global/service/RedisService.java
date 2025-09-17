package com.ssafy.fintech.gifthub.global.service;

import com.ssafy.fintech.gifthub.global.dto.PriceInfo;

import java.time.LocalDate;

public interface RedisService {
    void savePriceInfo(String brand, String menu, LocalDate date, PriceInfo priceInfo);
    PriceInfo getPriceInfo(String brand, String menu, LocalDate date);
    void addPriceInfo(String brand, String menu, int additionalPrice);
}
