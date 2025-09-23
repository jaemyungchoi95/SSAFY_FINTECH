package com.ssafy.fintech.gifthub.global.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "user_not_found", "USER_NOT_FOUND", "사용자를 찾을 수 없습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "duplicate_email", "DUPLICATE_EMAIL", "이미 사용 중인 이메일입니다."),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "bad_request", "BAD_REQUEST", "잘못된 요청입니다."),
    INVALID_GIFTICON_STATE(HttpStatus.BAD_REQUEST, "bad_request", "BAD_REQUEST", "기프티콘 상태가 올바르지 않습니다."),
    BRAND_TITLE_NOT_MATCHED(HttpStatus.NOT_FOUND, "brand_title_not_matched", "BRAND_TITLE_NOT_MATCHED", "브랜드, 타이틀과 매치하는 정보를 찾을 수 없습니다."),
    S3_UPLOAD_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "s3_upload_error", "S3_UPLOAD_ERROR", "S3 업로드에 실패했습니다."),
    PRESIGNED_URL_GENERATION_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "presigned_url_generation_error", "PRESIGNED_URL_GENERATION_ERROR", "Presigned URL 생성 오류가 발생했습니다."),
    GIFTICON_STATUS_CONVERT_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "gifticon_status_convert_error", "GIFTICON_STATUS_CONVERT_ERROR", "파라미터를 Gifticon 상태로 변경 중 오류가 발생했습니다."),
    GIFTICON_NOT_FOUND(HttpStatus.NOT_FOUND, "gifticon_not_found", "GIFTICON_NOT_FOUND", "기프티콘을 찾을 수 없습니다."),
    UNAUTHORIZED(HttpStatus.FORBIDDEN, "unauthorized", "UNAUTHORIZED", "권한이 없습니다."),
    GIFTICON_STATUS_UNAVAILABLE(HttpStatus.BAD_REQUEST, "gifticon_status_unavailable", "GIFTICON_STATUS_UNAVAILABLE", "기프티콘이 판매 가능한 상태가 아닙니다."),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "post_not_found", "POST_NOT_FOUND", "게시글을 찾을 수 없습니다."),
    POST_NOT_ACTIVE(HttpStatus.BAD_REQUEST, "post_not_active", "POST_NOT_ACTIVE", "비활성화된 게시글입니다."),
    INSUFFICIENT_BALANCE(HttpStatus.BAD_REQUEST, "insufficient_balance", "INSUFFICIENT_BALANCE", "잔액이 부족합니다."),
    SELF_PURCHASE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "self_purchase_not_allowed", "SELF_PURCHASE_NOT_ALLOWED", "자신의 상품은 구매할 수 없습니다."),
    PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "payment_not_found", "PAYMENT_NOT_FOUND", "결제 내역을 찾을 수 없습니다."),
    PAYMENT_NOT_PENDING(HttpStatus.BAD_REQUEST, "payment_not_pending", "PAYMENT_NOT_PENDING", "처리 대기 중인 결제가 아닙니다."),
    UNAUTHORIZED_PAYMENT_ACCESS(HttpStatus.FORBIDDEN, "unauthorized_payment_access", "UNAUTHORIZED_PAYMENT_ACCESS", "해당 결제에 대한 권한이 없습니다."),
    INVALID_OFFER_PRICE(HttpStatus.BAD_REQUEST, "invalid_offer_price", "INVALID_OFFER_PRICE", "유효하지 않은 제안 금액입니다."),
    PAYMENT_PROCESSING_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "payment_processing_failed", "PAYMENT_PROCESSING_FAILED", "결제 처리 중 오류가 발생했습니다."),
    POST_ALREADY_SOLD(HttpStatus.BAD_REQUEST, "post_already_sold", "POST_ALREADY_SOLD", "이미 판매된 상품입니다."),
    UNAUTHORIZED_ACCESS(HttpStatus.FORBIDDEN, "unauthorized_access", "UNAUTHORIZED_ACCESS", "권한이 없습니다."),
    PAYMENT_ALREADY_PROCESSED(HttpStatus.BAD_REQUEST, "payment_already_processed", "PAYMENT_ALREADY_PROCESSED", "이미 처리된 결제입니다."),
    POST_NOT_AVAILABLE(HttpStatus.BAD_REQUEST, "post_not_available", "POST_NOT_AVAILABLE", "구매할 수 없는 게시글입니다."),
    PAYMENT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "payment_failed", "PAYMENT_FAILED", "결제에 실패했습니다."),
    FORK_NOT_FOUND(HttpStatus.NOT_FOUND, "fork_not_found", "FORK_NOT_FOUND", "가격 제안을 찾을 수 없습니다."),
    FORK_ALREADY_PROCESSED(HttpStatus.BAD_REQUEST, "fork_already_processed", "FORK_ALREADY_PROCESSED", "이미 처리된 가격 제안입니다."),
    DUPLICATE_OFFER(HttpStatus.BAD_REQUEST, "duplicate_offer", "DUPLICATE_OFFER", "이미 해당 상품에 제안을 보냈습니다."),
    FCM_TOKEN_NOT_FOUND(HttpStatus.NOT_FOUND, "fcm_token_not_found", "FCM_TOKEN_NOT_FOUND", "FCM 토큰을 찾을 수 없습니다."),
    FCM_SEND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "fcm_send_failed", "FCM_SEND_FAILED", "FCM 메시지 발송에 실패했습니다."),
    FCM_INITIALIZATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "fcm_initialization_failed", "FCM_INITIALIZATION_FAILED", "Firebase 초기화에 실패했습니다."),
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "notification_not_found", "NOTIFICATION_NOT_FOUND", "알림을 찾을 수 없습니다."),
    REDIS_KEY_NOT_FOUND(HttpStatus.NOT_FOUND, "redis_key_not_found", "REDIS_KEY_NOT_FOUND", "Redis에 등록되지 않은 Key값입니다."),
    GIFTICON_ACCESS_DENIED(HttpStatus.UNAUTHORIZED, "gifticon_access_denied", "GIFTICON_ACCESS_DENIED", "기프티콘 접근이 허용되지 않습니다."),
    USER_DELETED(HttpStatus.GONE, "user_deleted", "USER_DELETED", "삭제된 사용자입니다."),
    BRAND_NOT_FOUND(HttpStatus.NOT_FOUND, "brand_not_found", "BRAND_NOT_FOUND", "브랜드를 찾을 수 없습니다."),
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "menu_not_found", "MENU_NOT_FOUND", "메뉴를 찾을 수 없습니다."),
    OCR_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ocr_failed", "OCR_FAILED", "OCR 인식에 실패했습니다."),
    EXTERNAL_OCR_API_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "external_ocr_api_error", "EXTERNAL_OCR_API_ERROR", "외부 OCR API 호출에 실패했습니다."),
    PRICE_PARSE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "price_parse_error", "PRICE_PARSE_ERROR", "price parsing에 실패했습니다.");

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