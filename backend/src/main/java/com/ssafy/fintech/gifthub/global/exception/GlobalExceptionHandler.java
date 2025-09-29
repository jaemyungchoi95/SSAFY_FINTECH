package com.ssafy.fintech.gifthub.global.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;


/*
@GetMapping("/api/users/{id}")
public ResponseEntity<ApiResponse<UserDto>> get(@PathVariable Long id) {
    UserDto dto = userService.find(id)
        .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    return ResponseEntity.ok(ApiResponse.ok(dto));
}

[에러 response 예시]
{
  "type": "https://api.example.com/problems/user_not_found",
  "title": "USER_NOT_FOUND",
  "status": 404,
  "detail": "사용자를 찾을 수 없습니다.",
  "instance": "/api/users/123",
}
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final MediaType PROBLEM_JSON = MediaType.valueOf("application/problem+json");
    @Value("${app.backend.url}")
    private String problemBaseUrl;

    private ProblemDetail problem(HttpStatus status, String typeUrl, String title, String detail, String instance) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setType(URI.create(typeUrl));
        pd.setTitle(title);
        pd.setDetail(detail);
        pd.setInstance(URI.create(instance));
        return pd;
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ProblemDetail> handleCustom(CustomException ex, HttpServletRequest req) {
        ErrorCode code = ex.getErrorCode();
        String typeUrl = problemBaseUrl + code.typeSlug;
        ProblemDetail pd = problem(
                code.httpStatus,
                typeUrl,
                code.title,
                ex.getDetailOverride(),
                req.getRequestURI()
        );
        return ResponseEntity.status(code.httpStatus)
                .contentType(PROBLEM_JSON)
                .body(pd);
    }

    /** 마지막 안전망(선택) */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnknown(Exception ex, HttpServletRequest req) {
        // 내부 로그는 남기되, 사용자 응답은 일반화
        org.slf4j.LoggerFactory.getLogger(getClass()).error("Unexpected error", ex);
        String typeUrl = problemBaseUrl + "/internal_error";


        ProblemDetail pd = problem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                typeUrl,
                "INTERNAL_ERROR",
                "Unexpected server error",
                req.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(PROBLEM_JSON)
                .body(pd);
    }
}