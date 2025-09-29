package com.ssafy.fintech.gifthub.global.service;

import com.ssafy.fintech.gifthub.brand.dto.BrandMenuQueryDto;
import com.ssafy.fintech.gifthub.global.dto.PriceInfo;

import java.time.LocalDate;
import java.util.List;

public interface RedisService {
    PriceInfo getPriceInfo(String brand, String menu, LocalDate date);
    void addPriceInfo(String brand, String menu, int additionalPrice);
    List<BrandMenuQueryDto> getBrandMenuDetails();
    void setBrandMenuDetails(List<BrandMenuQueryDto> brandMenuDetails);
}
