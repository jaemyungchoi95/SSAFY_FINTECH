package com.ssafy.fintech.gifthub.brand.dto;

public record BrandResponseDto(Long brandId, String name, String imageUrl) {
    public static BrandResponseDto create(Long id, String name, String imageUrl) {
        return new BrandResponseDto(id, name, imageUrl);
    }
}