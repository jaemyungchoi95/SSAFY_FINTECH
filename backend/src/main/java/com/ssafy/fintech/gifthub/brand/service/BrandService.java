package com.ssafy.fintech.gifthub.brand.service;

import com.ssafy.fintech.gifthub.brand.dto.BrandResponseDto;

import java.util.List;

public interface BrandService {
    List<BrandResponseDto> getBrands();
}
