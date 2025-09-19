package com.ssafy.fintech.gifthub.brand.dto;

public record MyBrandResponseDto(Long brandId, String name) {
    public static MyBrandResponseDto of(Long brandId, String name) {
        return new MyBrandResponseDto(brandId, name);
    }
}
