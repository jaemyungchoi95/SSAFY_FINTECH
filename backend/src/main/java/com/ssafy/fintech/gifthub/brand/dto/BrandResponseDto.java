package com.ssafy.fintech.gifthub.brand.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BrandResponseDto {
    private Long id;
    private String name;
    private String presignedUrl;

    public static BrandResponseDto create(Long id, String name, String presignedUrl) {
        return BrandResponseDto
                .builder()
                .id(id)
                .name(name)
                .presignedUrl(presignedUrl)
                .build();
    }
}
