package com.ssafy.fintech.gifthub.global.service;

import com.ssafy.fintech.gifthub.global.dto.PriceInfo;

import java.time.LocalDate;

public interface RedisService {
    void savePriceInfo(LocalDate date, PriceInfo priceInfo);
    PriceInfo getPriceInfo(LocalDate date);
}
