package com.ssafy.fintech.gifthub.payments.dto.request;

public record OfferPurchaseRequestDto(
        Integer offerPrice
) {
    public static OfferPurchaseRequestDto of(int offerPrice) {
        return new OfferPurchaseRequestDto(offerPrice);
    }
}