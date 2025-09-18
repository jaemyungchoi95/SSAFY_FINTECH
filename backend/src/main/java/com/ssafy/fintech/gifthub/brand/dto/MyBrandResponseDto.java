package com.ssafy.fintech.gifthub.brand.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MyBrandResponseDto {
    private Long brandId;
    private String name;

    public static MyBrandResponseDto of(Long brandId, String name) {
        return MyBrandResponseDto.builder()
                .brandId(brandId)
                .name(name)
                .build();
    }
}