package com.ssafy.fintech.gifthub.gifticon.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GifticonStatusCountResponseDto {
    private Long available;
    private Long forSale;
    private Long used;

    public static GifticonStatusCountResponseDto create(
            Long available, Long forSale, Long used
    ) {
        return GifticonStatusCountResponseDto
                .builder()
                .available(available)
                .forSale(forSale)
                .used(used)
                .build();
    }
}
