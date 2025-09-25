package com.ssafy.fintech.gifthub.fcm.repository;

import com.ssafy.fintech.gifthub.fcm.entity.FcmToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {

    /**
     * 특정 사용자의 모든 FCM 토큰 조회
     */
    @Query("SELECT f FROM FcmToken f WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<FcmToken> findByUserId(@Param("userId") Long userId);

    /**
     * 특정 사용자의 유효한 FCM 토큰만 조회
     */
    @Query("SELECT f FROM FcmToken f WHERE f.user.id = :userId AND (f.expiredAt IS NULL OR f.expiredAt > :now) ORDER BY f.createdAt DESC")
    List<FcmToken> findValidTokensByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    /**
     * 토큰 문자열로 FCM 토큰 조회
     */
    Optional<FcmToken> findByToken(String token);

    /**
     * 만료된 토큰들 조회 (정리용)
     */
    @Query("SELECT f FROM FcmToken f WHERE f.expiredAt IS NOT NULL AND f.expiredAt < :now")
    List<FcmToken> findExpiredTokens(@Param("now") LocalDateTime now);

    /**
     * 특정 사용자의 특정 토큰 존재 여부 확인
     */
    boolean existsByUserIdAndToken(Long userId, String token);

    /**
     * 특정 사용자의 모든 FCM 토큰 삭제
     */
    @Modifying
    @Query("DELETE FROM FcmToken f WHERE f.user.id = :userId")
    int deleteByUserId(@Param("userId") Long userId);
}
