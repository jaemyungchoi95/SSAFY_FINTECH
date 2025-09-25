package com.ssafy.fintech.gifthub.ocr.dto;

public record GifticonOcrDto(
        Long brandId,
        String brandName,
        Long menuId,
        String menuTitle,
        String expiresAt
) {
}
