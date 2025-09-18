package com.ssafy.fintech.gifthub.fcm.service;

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

@Slf4j(topic = "FcmTokenServiceImpl")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FcmTokenServiceImpl implements FcmTokenService {

    private final FcmTokenRepository fcmTokenRepository;
    private final UserRepository userRepository;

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
                        existingToken.updateExpiredAt(LocalDateTime.now().plusMonths(2)); // 2개월 후 만료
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
                LocalDateTime.now().plusMonths(2) // 2개월 후 만료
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
}
```

### **Step 7: FcmController 생성**

```java:src/main/java/com/ssafy/fintech/gifthub/fcm/controller/FcmController.java
package com.ssafy.fintech.gifthub.fcm.controller;

import com.ssafy.fintech.gifthub.fcm.dto.request.RegisterFcmTokenRequestDto;
import com.ssafy.fintech.gifthub.fcm.dto.response.FcmTokenResponseDto;
import com.ssafy.fintech.gifthub.fcm.service.FcmTokenService;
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

    private final FcmTokenService fcmTokenService;

    // FCM 토큰 등록
    @PostMapping("/tokens")
    public ResponseEntity<ApiResponse<FcmTokenResponseDto>> registerToken(@UserId Long userId,
                                                                          @Valid @RequestBody RegisterFcmTokenRequestDto requestDto) {
        log.info("FCM 토큰 등록 요청 - userId: {}", userId);

        FcmTokenResponseDto response = fcmTokenService.registerToken(userId, requestDto);
        
        return ResponseEntity.ok(
                ApiResponse.created(response)
        );
    }

    // 내 FCM 토큰 목록 조회
    @GetMapping("/tokens")
    public ResponseEntity<ApiResponse<List<FcmTokenResponseDto>>> getMyTokens(@UserId Long userId) {
        List<FcmTokenResponseDto> tokens = fcmTokenService.getMyTokens(userId);
        
        return ResponseEntity.ok(
                ApiResponse.ok(tokens)
        );
    }

    // FCM 토큰 삭제
    @DeleteMapping("/tokens/{token}")
    public ResponseEntity<ApiResponse<Void>> deleteToken(@UserId Long userId,
                                                         @PathVariable String token) {
        log.info("FCM 토큰 삭제 요청 - userId: {}, token: {}...", userId, token.substring(0, Math.min(token.length(), 20)));

        fcmTokenService.deleteToken(userId, token);
        
        return ResponseEntity.ok(
                ApiResponse.noContent()
        );
    }

    // 내 모든 FCM 토큰 삭제
    @DeleteMapping("/tokens")
    public ResponseEntity<ApiResponse<Void>> deleteAllTokens(@UserId Long userId) {
        log.info("모든 FCM 토큰 삭제 요청 - userId: {}", userId);

        fcmTokenService.deleteAllTokens(userId);
        
        return ResponseEntity.ok(
                ApiResponse.noContent()
        );
    }
}
```

### **Step 8: 테스트용 푸시 발송 API 추가**

기존 `TestController`에 테스트용 푸시 발송 기능을 추가하겠습니다:
```
