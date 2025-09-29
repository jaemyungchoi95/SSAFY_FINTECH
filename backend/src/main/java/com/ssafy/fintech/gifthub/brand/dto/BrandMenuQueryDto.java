package com.ssafy.fintech.gifthub.brand.dto;

public record BrandMenuQueryDto(
        Long brandId,
        String brandName,
        Long menuId,
        String menuTitle
) {
}
