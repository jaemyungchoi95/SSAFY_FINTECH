package com.ssafy.fintech.gifthub.fcm.controller;

import com.ssafy.fintech.gifthub.fcm.dto.request.RegisterFcmTokenRequestDto;
import com.ssafy.fintech.gifthub.fcm.dto.response.FcmTokenResponseDto;
import com.ssafy.fintech.gifthub.fcm.service.FcmService;
import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j(topic = "FcmController")
@RestController
@RequestMapping("/api/fcm")
@RequiredArgsConstructor
public class FcmController {

    private final FcmService fcmService;

    // FCM 토큰 등록
    @PostMapping("/tokens")
    public ResponseEntity<ApiResponse<FcmTokenResponseDto>> registerToken(
            @UserId Long userId,
            @Valid @RequestBody RegisterFcmTokenRequestDto requestDto
    ) {
        log.info("FCM 토큰 등록 요청 - userId: {}", userId);
        FcmTokenResponseDto response = fcmService.registerToken(userId, requestDto);
        return ResponseEntity.ok(ApiResponse.created(response, "FCM 토큰이 등록되었습니다."));
    }

    // 내 FCM 토큰 목록 조회
    @GetMapping("/tokens")
    public ResponseEntity<ApiResponse<List<FcmTokenResponseDto>>> getMyTokens(@UserId Long userId) {
        List<FcmTokenResponseDto> tokens = fcmService.getMyTokens(userId);
        return ResponseEntity.ok(ApiResponse.ok(tokens, "FCM 토큰 목록 조회에 성공하였습니다."));
    }

    // 특정 FCM 토큰 삭제
    @DeleteMapping("/tokens/{token}")
    public ResponseEntity<ApiResponse<Void>> deleteToken(
            @UserId Long userId,
            @PathVariable String token
    ) {
        log.info("FCM 토큰 삭제 요청 - userId: {}, token: {}...", userId, token.substring(0, Math.min(token.length(), 20)));
        fcmService.deleteToken(userId, token);
        return ResponseEntity.ok(ApiResponse.noContent("FCM 토큰이 삭제되었습니다."));
    }

    // 내 모든 FCM 토큰 삭제
    @DeleteMapping("/tokens")
    public ResponseEntity<ApiResponse<Void>> deleteAllTokens(@UserId Long userId) {
        log.info("모든 FCM 토큰 삭제 요청 - userId: {}", userId);
        fcmService.deleteAllTokens(userId);
        return ResponseEntity.ok(ApiResponse.noContent("모든 FCM 토큰이 삭제되었습니다."));
    }
}
