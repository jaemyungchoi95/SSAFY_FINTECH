package com.ssafy.fintech.gifthub.global.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "user_not_found", "USER_NOT_FOUND", "사용자를 찾을 수 없습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "duplicate_email", "DUPLICATE_EMAIL", "이미 사용 중인 이메일입니다."),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "bad_request", "BAD_REQUEST", "잘못된 요청입니다."),
    INVALID_GIFTICON_STATE(HttpStatus.BAD_REQUEST, "bad_request", "BAD_REQUEST", "기프티콘 상태가 올바르지 않습니다."),
    GIFTICON_NOT_FOUND(HttpStatus.NOT_FOUND, "gifticon_not_found", "GIFTICON_NOT_FOUND", "기프티콘을 찾을 수 없습니다."),
    UNAUTHORIZED(HttpStatus.FORBIDDEN, "unauthorized", "UNAUTHORIZED", "권한이 없습니다."),
    GIFTICON_STATUS_UNAVAILABLE(HttpStatus.BAD_REQUEST, "gifticon_status_unavailable", "GIFTICON_STATUS_UNAVAILABLE", "기프티콘이 판매 가능한 상태가 아닙니다."),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "post_not_found", "POST_NOT_FOUND", "게시글을 찾을 수 없습니다."),
    POST_NOT_ACTIVE(HttpStatus.BAD_REQUEST, "post_not_active", "POST_NOT_ACTIVE", "비활성화된 게시글입니다."),
    FCM_INITIALIZATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "fcm_initialization_failed", "FCM_INITIALIZATION_FAILED", "FCM 초기화에 실패했습니다."),
    FCM_TOKEN_INVALID(HttpStatus.BAD_REQUEST, "fcm_token_invalid", "FCM_TOKEN_INVALID", "유효하지 않은 FCM 토큰입니다."),
    FCM_TOKEN_NOT_FOUND(HttpStatus.NOT_FOUND, "fcm_token_not_found", "FCM_TOKEN_NOT_FOUND", "FCM 토큰을 찾을 수 없습니다."),
    FCM_SEND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "fcm_send_failed", "FCM_SEND_FAILED", "FCM 메시지 발송에 실패했습니다.");

    public final HttpStatus httpStatus;
    public final String typeSlug;
    public final String title;
    public final String defaultDetail;

    ErrorCode(HttpStatus httpStatus, String typeSlug, String title, String defaultDetail) {
        this.httpStatus = httpStatus;
        this.typeSlug = typeSlug;
        this.title = title;
        this.defaultDetail = defaultDetail;
    }

    public String typeUrl() {
        return "/problems/" + typeSlug;
    }
}