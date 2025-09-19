package com.ssafy.fintech.gifthub.menu.dto;

import java.time.LocalDate;

public record PriceHistoryDto(LocalDate date, int averagePrice) {
    public static PriceHistoryDto of(LocalDate date, int averagePrice) {
        return new PriceHistoryDto(date, averagePrice);
    }
}