package com.ssafy.fintech.gifthub.gifticon.repository;

import com.ssafy.fintech.gifthub.gifticon.dto.GifticonQueryResultDto;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;

@Repository
public interface GifticonRepository extends JpaRepository<Gifticon, Long> {
    Long countByUserIdAndStatus(Long userId, GifticonStatus status);

    @Query("SELECT new com.ssafy.fintech.gifthub.gifticon.dto.GifticonQueryResultDto(g.id, i.bucket, i.s3Key, b.name, m.name, g.expiresAt) " +
            "FROM Gifticon g " +
            "JOIN g.menu.s3Image i " +
            "JOIN g.menu m " +
            "JOIN m.brand b " +
            "WHERE g.user.id = :userId AND g.status = com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus.AVAILABLE AND b.name = :brandName " +
            "ORDER BY g.expiresAt ASC, g.id ASC")
    List<GifticonQueryResultDto> findByUserIdAndBrandName(
            @Param("userId") Long userId,
            @Param("brandName") String brandName
    );

    @Query("SELECT new com.ssafy.fintech.gifthub.gifticon.dto.GifticonQueryResultDto(g.id, i.bucket, i.s3Key, b.name, m.name, g.expiresAt) " +
            "FROM Gifticon g " +
            "JOIN g.s3Image i " +
            "JOIN g.menu m " +
            "JOIN m.brand b " +
            "WHERE g.user.id = :userId AND g.status = :status " +
            "AND (:cursorExpiresAt IS NULL OR g.expiresAt > :cursorExpiresAt OR (g.expiresAt = :cursorExpiresAt AND g.id > :cursorId)) " +
            "ORDER BY g.expiresAt ASC, g.id ASC")
    List<GifticonQueryResultDto> findByUserIdAndStatusOrderByExpiresAtAsc(
            @Param("userId") Long userId,
            @Param("status") GifticonStatus status,
            @Param("cursorExpiresAt") LocalDate cursorExpiresAt,
            @Param("cursorId") Long cursorId,
            Pageable pageable
    );

    @Query("SELECT new com.ssafy.fintech.gifthub.gifticon.dto.GifticonQueryResultDto(g.id, p.id, i.bucket, i.s3Key, b.name, m.name, g.expiresAt, p.createdAt) " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.s3Image i " +
            "JOIN g.menu m " +
            "JOIN m.brand b " +
            "WHERE p.seller.id = :userId " +
            "AND g.status = com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus.FOR_SALE " +
            "AND p.isActive = true " +
            "AND (:cursorCreatedAt IS NULL OR p.createdAt < :cursorCreatedAt OR (p.createdAt = :cursorCreatedAt AND p.id < :cursorId)) " +
            "ORDER BY p.createdAt DESC, p.id DESC")
    List<GifticonQueryResultDto> findForSaleByUserIdOrderByCreatedAtDesc(
            @Param("userId") Long userId, // 조수인바보(리뷰확인용ㅎ)
            @Param("cursorCreatedAt") LocalDateTime cursorCreatedAt,
            @Param("cursorId") Long cursorId,
            Pageable pageable
    );
}

