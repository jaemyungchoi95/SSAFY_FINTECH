package com.ssafy.fintech.gifthub.fcm.service;

import com.google.firebase.messaging.*;
import com.ssafy.fintech.gifthub.fcm.entity.FcmToken;
import com.ssafy.fintech.gifthub.fcm.repository.FcmTokenRepository;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j(topic = "FcmServiceImpl")
@Service
@RequiredArgsConstructor
public class FcmServiceImpl implements FcmService {

    private final FcmTokenRepository fcmTokenRepository;

    @Override
    public void sendMessageToToken(String token, String title, String body, Map<String, String> data) {
        try {
            Message.Builder messageBuilder = Message.builder()
                    .setToken(token)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build());

            if (data != null && !data.isEmpty()) {
                messageBuilder.putAllData(data);
            }

            Message message = messageBuilder.build();
            String response = FirebaseMessaging.getInstance().send(message);
            
            log.info("FCM 메시지 발송 성공 - token: {}, title: {}, response: {}", 
                    token.substring(0, Math.min(token.length(), 20)) + "...", title, response);
                    
        } catch (FirebaseMessagingException e) {
            log.error("FCM 메시지 발송 실패 - token: {}, title: {}, error: {}", 
                    token.substring(0, Math.min(token.length(), 20)) + "...", title, e.getMessage());
            
            // 토큰이 무효한 경우 로그만 남기고 예외는 던지지 않음
            if (isInvalidToken(e)) {
                log.warn("무효한 FCM 토큰 발견: {}", token.substring(0, Math.min(token.length(), 20)) + "...");
            } else {
                throw CustomException.of(ErrorCode.FCM_SEND_FAILED, "FCM 메시지 발송 실패: " + e.getMessage());
            }
        }
    }

    @Override
    public void sendMessageToUser(Long userId, String title, String body, Map<String, String> data) {
        List<FcmToken> validTokens = fcmTokenRepository.findValidTokensByUserId(userId, LocalDateTime.now());
        
        if (validTokens.isEmpty()) {
            log.warn("사용자 {}의 유효한 FCM 토큰이 없습니다.", userId);
            return;
        }

        log.info("사용자 {}에게 {} 개의 기기로 메시지 발송 시작", userId, validTokens.size());
        
        for (FcmToken fcmToken : validTokens) {
            sendMessageToToken(fcmToken.getToken(), title, body, data);
        }
    }

    private boolean isInvalidToken(FirebaseMessagingException e) {
        return e.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED ||
               e.getMessagingErrorCode() == MessagingErrorCode.INVALID_ARGUMENT;
    }
}
