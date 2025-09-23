package com.ssafy.fintech.gifthub.fcm.service;

import com.google.firebase.messaging.*;
import com.ssafy.fintech.gifthub.fcm.dto.request.RegisterFcmTokenRequestDto;
import com.ssafy.fintech.gifthub.fcm.dto.response.FcmTokenResponseDto;
import com.ssafy.fintech.gifthub.fcm.entity.FcmToken;
import com.ssafy.fintech.gifthub.fcm.repository.FcmTokenRepository;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j(topic = "FcmServiceImpl")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FcmServiceImpl implements FcmService {

    private final FcmTokenRepository fcmTokenRepository;
    private final UserRepository userRepository;

    // ========== FCM 토큰 관리 ==========
    
    @Transactional
    @Override
    public FcmTokenResponseDto registerToken(Long userId, RegisterFcmTokenRequestDto requestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        // 기존에 같은 토큰이 있는지 확인
        fcmTokenRepository.findByToken(requestDto.token())
                .ifPresent(existingToken -> {
                    // 같은 사용자의 토큰이면 만료시간만 업데이트
                    if (existingToken.getUser().getId().equals(userId)) {
                        existingToken.updateExpiredAt(LocalDateTime.now().plusMonths(2));
                        log.info("기존 FCM 토큰 만료시간 업데이트 - userId: {}, tokenId: {}", userId, existingToken.getId());
                        return;
                    } else {
                        // 다른 사용자의 토큰이면 기존 토큰 삭제 후 새로 등록
                        fcmTokenRepository.delete(existingToken);
                        log.info("다른 사용자의 FCM 토큰 삭제 후 재등록 - 기존 userId: {}, 새 userId: {}", 
                                existingToken.getUser().getId(), userId);
                    }
                });

        // 새 토큰 생성
        FcmToken fcmToken = FcmToken.of(
                requestDto.token(), 
                user, 
                LocalDateTime.now().plusMonths(2)
        );

        fcmTokenRepository.save(fcmToken);
        log.info("새 FCM 토큰 등록 완료 - userId: {}, tokenId: {}", userId, fcmToken.getId());

        return FcmTokenResponseDto.from(fcmToken);
    }

    @Override
    public List<FcmTokenResponseDto> getMyTokens(Long userId) {
        List<FcmToken> tokens = fcmTokenRepository.findByUserId(userId);
        
        return tokens.stream()
                .map(FcmTokenResponseDto::from)
                .toList();
    }

    @Transactional
    @Override
    public void deleteToken(Long userId, String token) {
        FcmToken fcmToken = fcmTokenRepository.findByToken(token)
                .orElseThrow(() -> CustomException.of(ErrorCode.FCM_TOKEN_NOT_FOUND));

        // 토큰 소유자 확인
        if (!fcmToken.getUser().getId().equals(userId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED);
        }

        fcmTokenRepository.delete(fcmToken);
        log.info("FCM 토큰 삭제 완료 - userId: {}, tokenId: {}", userId, fcmToken.getId());
    }

    @Transactional
    @Override
    public void deleteAllTokens(Long userId) {
        List<FcmToken> userTokens = fcmTokenRepository.findByUserId(userId);
        
        if (!userTokens.isEmpty()) {
            fcmTokenRepository.deleteAll(userTokens);
            log.info("사용자의 모든 FCM 토큰 삭제 완료 - userId: {}, 삭제된 토큰 수: {}", userId, userTokens.size());
        }
    }

    @Transactional
    @Override
    public void cleanupExpiredTokens() {
        List<FcmToken> expiredTokens = fcmTokenRepository.findExpiredTokens(LocalDateTime.now());
        
        if (!expiredTokens.isEmpty()) {
            fcmTokenRepository.deleteAll(expiredTokens);
            log.info("만료된 FCM 토큰 정리 완료 - 삭제된 토큰 수: {}", expiredTokens.size());
        }
    }

    // ========== FCM 메시지 발송 ==========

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
