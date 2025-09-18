package com.ssafy.fintech.gifthub.fcm.service;

import java.util.Map;

public interface FcmService {
    
    /**
     * 특정 토큰으로 메시지 발송
     */
    void sendMessageToToken(String token, String title, String body, Map<String, String> data);
    
    /**
     * 특정 사용자의 모든 기기로 메시지 발송
     */
    void sendMessageToUser(Long userId, String title, String body, Map<String, String> data);
}
