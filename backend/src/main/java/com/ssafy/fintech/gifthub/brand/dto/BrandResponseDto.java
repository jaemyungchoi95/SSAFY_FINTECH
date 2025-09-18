package com.ssafy.fintech.gifthub.brand.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BrandResponseDto {
    private Long brandId;
    private String name;
    private String imageUrl;

    public static BrandResponseDto create(Long id, String name, String imageUrl) {
        return BrandResponseDto
                .builder()
                .brandId(id)
                .name(name)
                .imageUrl(imageUrl)
                .build();
    }
}
