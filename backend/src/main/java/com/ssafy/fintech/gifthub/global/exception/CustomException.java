package com.ssafy.fintech.gifthub.global.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String detailOverride;

    private CustomException(ErrorCode errorCode) {
        super(errorCode.defaultDetail);
        this.errorCode = errorCode;
        this.detailOverride = null;
    }

    private CustomException(ErrorCode errorCode, String detailOverride) {
        super(detailOverride);
        this.errorCode = errorCode;
        this.detailOverride = detailOverride;
    }

    private CustomException(ErrorCode errorCode, String detailOverride, Throwable cause) {
        super(detailOverride != null ? detailOverride : errorCode.defaultDetail, cause);
        this.errorCode = errorCode;
        this.detailOverride = detailOverride;
    }

    /** 기본 detail 사용 */
    public static CustomException of(ErrorCode code) {
        return new CustomException(code);
    }

    /** detail 메시지 커스터마이징 */
    public static CustomException of(ErrorCode code, String detail) {
        return new CustomException(code, detail);
    }

    /** 원인 예외(cause)까지 보존 */
    public static CustomException of(ErrorCode code, String detail, Throwable cause) {
        return new CustomException(code, detail, cause);
    }
}