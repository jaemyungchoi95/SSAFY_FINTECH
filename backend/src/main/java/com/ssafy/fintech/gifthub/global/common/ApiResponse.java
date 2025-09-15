package com.ssafy.fintech.gifthub.global.common;

import org.springframework.http.HttpStatus;

/** 성공 응답 전용. 실패는 ProblemDetail 사용. */
public record ApiResponse<T>(
        int status,     // 200, 201 ...
        String message, // "OK", "CREATED" ...
        T data          // 본문
) {
    public static <T> ApiResponse<T> of(HttpStatus status, String message, T data) {
        return new ApiResponse<>(status.value(), message, data);
    }
    public static <T> ApiResponse<T> ok(T data) {
        return of(HttpStatus.OK, "OK", data);
    }

    public static <T> ApiResponse<T> ok() {
        return of(HttpStatus.OK, "OK", null);
    }

    public static <T> ApiResponse<T> created(T data) {
        return of(HttpStatus.CREATED, "CREATED", data);
    }

    public static <T> ApiResponse<T> created() {
        return of(HttpStatus.CREATED, "CREATED", null);
    }

    public static <T> ApiResponse<T> accepted(T data) {
        return of(HttpStatus.ACCEPTED, "ACCEPTED", data);
    }

    public static <T> ApiResponse<T> accepted() {
        return of(HttpStatus.ACCEPTED, "ACCEPTED", null);
    }

    public static <T> ApiResponse<T> noContent() {
        return of(HttpStatus.NO_CONTENT, "NO_CONTENT", null);
    }
}