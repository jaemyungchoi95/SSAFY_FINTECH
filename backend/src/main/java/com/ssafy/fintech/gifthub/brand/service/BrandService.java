package com.ssafy.fintech.gifthub.brand.service;

import com.ssafy.fintech.gifthub.brand.dto.BrandResponseDto;
import com.ssafy.fintech.gifthub.brand.dto.MyBrandResponseDto;

import java.util.List;

public interface BrandService {
    List<BrandResponseDto> getBrands();
    List<MyBrandResponseDto> getMyBrands(Long userId);
}
