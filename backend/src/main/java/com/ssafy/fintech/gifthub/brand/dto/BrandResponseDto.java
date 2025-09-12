package com.ssafy.fintech.gifthub.brand.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BrandResponseDto {
    private Long id;
    private String name;
    private String logoUrl;
}
