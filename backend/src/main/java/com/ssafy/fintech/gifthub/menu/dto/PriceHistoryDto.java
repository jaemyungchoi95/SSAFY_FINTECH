package com.ssafy.fintech.gifthub.menu.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class PriceHistoryDto {

    private LocalDate date;

    private int averagePrice;

    public static PriceHistoryDto of(LocalDate date, int averagePrice) {
        return PriceHistoryDto.builder()
            .date(date)
            .averagePrice(averagePrice)
            .build();
    }
}
