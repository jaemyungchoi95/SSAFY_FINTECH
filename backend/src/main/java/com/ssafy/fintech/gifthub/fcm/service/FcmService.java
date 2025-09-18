package com.ssafy.fintech.gifthub.fcm.service;

import com.ssafy.fintech.gifthub.fcm.dto.request.RegisterFcmTokenRequestDto;
import com.ssafy.fintech.gifthub.fcm.dto.response.FcmTokenResponseDto;

import java.util.List;
import java.util.Map;

public interface FcmService {
    
    // FCM 토큰 관리
    FcmTokenResponseDto registerToken(Long userId, RegisterFcmTokenRequestDto requestDto);
    List<FcmTokenResponseDto> getMyTokens(Long userId);
    void deleteToken(Long userId, String token);
    void deleteAllTokens(Long userId);
    void cleanupExpiredTokens();
    
    // FCM 메시지 발송
    void sendMessageToToken(String token, String title, String body, Map<String, String> data);
    void sendMessageToUser(Long userId, String title, String body, Map<String, String> data);
}
