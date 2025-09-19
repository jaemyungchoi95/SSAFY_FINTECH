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
    REDIS_KEY_NOT_FOUND(HttpStatus.NOT_FOUND, "redis_key_not_found", "REDIS_KEY_NOT_FOUND", "Redis에 등록되지 않은 Key값입니다."),
    GIFTICON_ACCESS_DENIED(HttpStatus.UNAUTHORIZED, "gifticon_access_denied", "GIFTICON_ACCESS_DENIED", "기프티콘 접근이 허용되지 않습니다."),
    USER_DELETED(HttpStatus.GONE, "user_deleted", "USER_DELETED", "삭제된 사용자입니다.");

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
}