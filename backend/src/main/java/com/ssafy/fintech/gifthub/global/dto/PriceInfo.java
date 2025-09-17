package com.ssafy.fintech.gifthub.global.dto;

import lombok.Getter;

@Getter
public class PriceInfo {

    private int totalPrice;
    private int tradeCount;

    public void addPrice(int price) {
        totalPrice += price;
        tradeCount++;
    }

}
