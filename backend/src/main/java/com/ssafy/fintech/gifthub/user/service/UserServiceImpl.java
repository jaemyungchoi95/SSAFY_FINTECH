package com.ssafy.fintech.gifthub.user.service;

import com.ssafy.fintech.gifthub.auth.service.CustomOAuth2User;
import com.ssafy.fintech.gifthub.auth.util.JwtUtil;
import com.ssafy.fintech.gifthub.fcm.repository.FcmTokenRepository;
import com.ssafy.fintech.gifthub.forks.repository.ForkRepository;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.notification.repository.NotificationRepository;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.event.UserRegisteredEvent;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Slf4j(topic = "UserServiceImpl")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final GifticonRepository gifticonRepository;
    private final ForkRepository forkRepository;
    private final NotificationRepository notificationRepository;
    private final FcmTokenRepository fcmTokenRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final RedisTemplate<String, String> redisTemplate;
    private final JwtUtil jwtUtil;

    private static final String BLACKLIST_PREFIX = "blacklist:token:";

    @Override
    @Transactional
    public User processOAuth2User(CustomOAuth2User oAuth2User) {
        String email = oAuth2User.getEmail();
        String name  = oAuth2User.getUserName();

        return userRepository.findByEmail(email)
                .map(existingUser -> {
                    if (existingUser.isDeleted()) {
                        log.info("탈퇴한 사용자 재가입: {}", email);
                        existingUser.reactivate();
                        existingUser.updateProfile(name, email);

                        // 삭제된 기프티콘 중 만료되지 않은 것들을 복원
                        int reactivatedGifticonsCount = gifticonRepository.reactivateGifticonsByUserId(existingUser.getId());
                        log.info("재가입 시 기프티콘 복원 완료 - userId: {}, 복원된 기프티콘 수: {}",
                                existingUser.getId(), reactivatedGifticonsCount);

                        // 재가입 사용자 이벤트 발행 (가입 축하 보너스 지급을 위해)
                        eventPublisher.publishEvent(UserRegisteredEvent.reactivatedUser(existingUser));
                        return existingUser;
                    }
                    log.info("기존 사용자 로그인: {}", email);
                    existingUser.updateProfile(name, email);
                    // 기존 사용자 로그인 이벤트 발행
                    eventPublisher.publishEvent(UserRegisteredEvent.existingUser(existingUser));
                    return existingUser; // 영속 상태 변경이라 save 생략 가능(JPA flush 시 반영)
                })
                .orElseGet(() -> {
                    log.info("신규 사용자 회원가입: {}", email);
                    User newUser = User.createForSso(email, name); // ← 팩토리 사용
                    User savedUser = userRepository.save(newUser);
                    // 신규 사용자 등록 이벤트 발행 (가입 축하 보너스 지급을 위해)
                    eventPublisher.publishEvent(UserRegisteredEvent.newUser(savedUser));
                    return savedUser;
                });
    }

    @Override
    public UserDetailResponseDto getMe(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> CustomException.of(ErrorCode.USER_NOT_FOUND)
        );

        if (user.isDeleted()) {
            throw CustomException.of(ErrorCode.USER_DELETED);
        }

        return UserDetailResponseDto.of(user);
    }

    @Transactional
    @Override
    public void deleteMe(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> CustomException.of(ErrorCode.USER_NOT_FOUND)
        );

        if (user.isDeleted()) {
            throw CustomException.of(ErrorCode.USER_DELETED);
        }

        user.markAsDeleted();
        userRepository.save(user);

        // 삭제된 사용자의 모든 활성 게시글 비활성화
        int deactivatedPostsCount = postRepository.deactivatePostsBySellerId(userId);

        // 삭제된 사용자의 모든 기프티콘을 DELETED 상태로 변경
        int deletedGifticonsCount = gifticonRepository.markGifticonsAsDeletedByUserId(userId);

        // 삭제된 사용자와 관련된 모든 가격 제안 취소
        int cancelledAsBuyerCount = forkRepository.cancelForksByBuyerId(userId);
        int cancelledAsSellerCount = forkRepository.cancelForksBySellerId(userId);

        // 삭제된 사용자의 모든 미읽음 알림을 읽음 처리
        int markedNotificationsCount = notificationRepository.markAllAsReadByUserId(userId);

        // 삭제된 사용자의 모든 FCM 토큰 제거
        int deletedFcmTokensCount = fcmTokenRepository.deleteByUserId(userId);

        log.info("사용자 소프트 삭제 완료: userId={}, deletedAt={}, 비활성화된 게시글 수={}, 삭제 처리된 기프티콘 수={}, 취소된 구매 제안 수={}, 취소된 판매 제안 수={}, 읽음 처리된 알림 수={}, 삭제된 FCM 토큰 수={}",
                userId, user.getDeletedAt(), deactivatedPostsCount, deletedGifticonsCount, cancelledAsBuyerCount, cancelledAsSellerCount, markedNotificationsCount, deletedFcmTokensCount);
    }

    @Override
    public void logout(String token) {
        try {
            // 토큰 유효성 검증
            if (!jwtUtil.validateToken(token)) {
                log.warn("유효하지 않은 토큰으로 로그아웃 시도");
                throw CustomException.of(ErrorCode.UNAUTHORIZED);
            }

            // 토큰의 남은 만료 시간 계산
            long remainingSeconds = jwtUtil.getRemainingExpirationSeconds(token);

            if (remainingSeconds <= 0) {
                log.info("이미 만료된 토큰으로 로그아웃 시도");
                return;
            }

            // Redis에 블랙리스트 키 생성
            String blacklistKey = BLACKLIST_PREFIX + token;

            // TTL은 토큰의 남은 만료 시간으로 설정
            redisTemplate.opsForValue().set(
                blacklistKey,
                "logout",
                Duration.ofSeconds(remainingSeconds)
            );

            String userId = jwtUtil.getUserIdFromToken(token);
            log.info("사용자 로그아웃 완료: userId={}, TTL={}초", userId, remainingSeconds);

        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            log.error("로그아웃 처리 중 오류 발생", e);
            throw CustomException.of(ErrorCode.BAD_REQUEST);
        }
    }
}