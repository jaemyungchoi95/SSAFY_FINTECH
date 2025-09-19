package com.ssafy.fintech.gifthub.global.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceInfo {

    private int totalPrice;
    private int tradeCount;

    public void addPrice(int price) {
        totalPrice += price;
        tradeCount++;
    }

    public static PriceInfo create() {
        return PriceInfo
                .builder()
                .totalPrice(0)
                .tradeCount(0)
                .build();
    }

}
