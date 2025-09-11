package com.ssafy.fintech.gifthub.gifticon.entity;

public enum GifticonStatus {
    AVAILABLE("사용가능"),
    USED("사용완료"),
    FOR_SALE("판매중"),
    EXPIRED("기간만료");

    private final String description;

    GifticonStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
