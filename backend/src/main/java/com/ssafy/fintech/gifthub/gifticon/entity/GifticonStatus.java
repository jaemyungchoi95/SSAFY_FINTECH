package com.ssafy.fintech.gifthub.gifticon.entity;

import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;

public enum GifticonStatus {
    AVAILABLE("사용가능"),
    USED("사용완료"),
    FOR_SALE("판매중"),
    EXPIRED("기간만료"),
    DELETED("삭제됨");

    private final String description;

    GifticonStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static GifticonStatus from(String statusString) {
        if (statusString.isBlank()) {
            throw CustomException.of(ErrorCode.GIFTICON_STATUS_CONVERT_ERROR);
        }
        try {
            return GifticonStatus.valueOf(statusString.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw CustomException.of(ErrorCode.GIFTICON_STATUS_CONVERT_ERROR);
        }
    }

}
