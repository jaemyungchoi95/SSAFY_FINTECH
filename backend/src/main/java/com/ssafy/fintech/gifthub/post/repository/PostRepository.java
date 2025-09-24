package com.ssafy.fintech.gifthub.post.repository;

import com.ssafy.fintech.gifthub.post.entity.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface PostRepository extends JpaRepository<Post, Long> {

    // 전체 조회 - 최신순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "WHERE p.isActive = true " +
            "ORDER BY p.createdAt DESC, p.id DESC"
    )
    Slice<Post> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    // 전체 조회 - 최신순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "WHERE p.isActive = true " +
            "AND (p.createdAt < :createdAt OR (p.createdAt = :createdAt AND p.id < :id)) " +
            "ORDER BY p.createdAt DESC, p.id DESC"
    )
    Slice<Post> findByIsActiveTrueWithCursorLatest(@Param("createdAt") LocalDateTime createdAt, @Param("id") Long id, Pageable pageable);

    // 브랜드별 조회 - 최신순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m " +
            "WHERE p.isActive = true AND m.brand.id = :brandId " +
            "ORDER BY p.createdAt DESC, p.id DESC"
    )
    Slice<Post> findByBrandIdAndIsActiveTrueOrderByCreatedAtDesc(@Param("brandId") Long brandId, Pageable pageable);

    // 브랜드별 조회 - 최신순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m " +
            "WHERE p.isActive = true AND m.brand.id = :brandId " +
            "AND (p.createdAt < :createdAt OR (p.createdAt = :createdAt AND p.id < :id)) " +
            "ORDER BY p.createdAt DESC, p.id DESC"
    )
    Slice<Post> findByBrandIdWithCursorLatest(@Param("brandId") Long brandId, @Param("createdAt") LocalDateTime createdAt, @Param("id") Long id, Pageable pageable);

    // 브랜드별 조회 - 가격순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m " +
            "WHERE p.isActive = true AND m.brand.id = :brandId " +
            "ORDER BY p.price ASC, p.id ASC"
    )
    Slice<Post> findByBrandIdAndIsActiveTrueOrderByPriceAsc(@Param("brandId") Long brandId, Pageable pageable);

    // 브랜드별 조회 - 가격순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m " +
            "WHERE p.isActive = true AND m.brand.id = :brandId " +
            "AND (p.price > :price OR (p.price = :price AND p.id > :id)) " +
            "ORDER BY p.price ASC, p.id ASC"
    )
    Slice<Post> findByBrandIdWithCursorPrice(@Param("brandId") Long brandId, @Param("price") int price, @Param("id") Long id, Pageable pageable);

    // 브랜드별 조회 - 유효기간순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m " +
            "WHERE p.isActive = true AND m.brand.id = :brandId " +
            "ORDER BY g.expiresAt ASC, p.id ASC"
    )
    Slice<Post> findByBrandIdAndIsActiveTrueOrderByExpiresAtAsc(@Param("brandId") Long brandId, Pageable pageable);

    // 브랜드별 조회 - 유효기간순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m WHERE p.isActive = true AND m.brand.id = :brandId AND (g.expiresAt > :expiresAt OR (g.expiresAt = :expiresAt AND p.id > :id)) ORDER BY g.expiresAt ASC, p.id ASC")
    Slice<Post> findByBrandIdWithCursorExpiry(@Param("brandId") Long brandId, @Param("expiresAt") LocalDate expiresAt, @Param("id") Long id, Pageable pageable);

    // 사용자별 조회 - 최신순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "WHERE p.isActive = true AND p.seller.id = :sellerId " +
            "ORDER BY p.createdAt DESC, p.id DESC"
    )
    Slice<Post> findBySellerIdAndIsActiveTrueOrderByCreatedAtDesc(@Param("sellerId") Long sellerId, Pageable pageable);

    // 사용자별 조회 - 최신순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "WHERE p.isActive = true AND p.seller.id = :sellerId " +
            "AND (p.createdAt < :createdAt OR (p.createdAt = :createdAt AND p.id < :id)) " +
            "ORDER BY p.createdAt DESC, p.id DESC"
    )
    Slice<Post> findBySellerIdWithCursorLatest(@Param("sellerId") Long sellerId, @Param("createdAt") LocalDateTime createdAt, @Param("id") Long id, Pageable pageable);

    // 사용자별 조회 - 가격순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "WHERE p.isActive = true AND p.seller.id = :sellerId " +
            "ORDER BY p.price ASC, p.id ASC"
    )
    Slice<Post> findBySellerIdAndIsActiveTrueOrderByPriceAsc(@Param("sellerId") Long sellerId, Pageable pageable);

    // 사용자별 조회 - 가격순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "WHERE p.isActive = true AND p.seller.id = :sellerId " +
            "AND (p.price > :price OR (p.price = :price AND p.id > :id)) " +
            "ORDER BY p.price ASC, p.id ASC"
    )
    Slice<Post> findBySellerIdWithCursorPrice(@Param("sellerId") Long sellerId, @Param("price") int price, @Param("id") Long id, Pageable pageable);

    // 사용자별 조회 - 유효기간순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "WHERE p.isActive = true AND p.seller.id = :sellerId " +
            "ORDER BY g.expiresAt ASC, p.id ASC"
    )
    Slice<Post> findBySellerIdAndIsActiveTrueOrderByExpiresAtAsc(@Param("sellerId") Long sellerId, Pageable pageable);

    // 사용자별 조회 - 유효기간순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "WHERE p.isActive = true AND p.seller.id = :sellerId " +
            "AND (g.expiresAt > :expiresAt OR (g.expiresAt = :expiresAt AND p.id > :id)) " +
            "ORDER BY g.expiresAt ASC, p.id ASC"
    )
    Slice<Post> findBySellerIdWithCursorExpiry(@Param("sellerId") Long sellerId, @Param("expiresAt") LocalDate expiresAt, @Param("id") Long id, Pageable pageable);


    // 키워드 검색 - 유효기간순 (첫 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m " +
            "JOIN m.brand b " +
            "WHERE p.isActive = true " +
            "AND (b.name LIKE CONCAT('%', :keyword, '%') " +
            "OR b.englishName LIKE CONCAT('%', :keyword, '%') " +
            "OR m.name LIKE CONCAT('%', :keyword, '%') " +
            "OR m.title LIKE CONCAT('%', :keyword, '%') " +
            "OR CAST(p.price AS string) LIKE CONCAT('%', :keyword, '%')) " +
            "ORDER BY g.expiresAt ASC, p.id ASC"
    )
    Slice<Post> findByKeywordAndIsActiveTrueOrderByExpiresAtAsc(@Param("keyword") String keyword, Pageable pageable);

    // 키워드 검색 - 유효기간순 (cursor 페이지)
    @Query("SELECT p " +
            "FROM Post p " +
            "JOIN p.gifticon g " +
            "JOIN g.menu m " +
            "JOIN m.brand b " +
            "WHERE p.isActive = true " +
            "AND (b.name LIKE CONCAT('%', :keyword, '%') " +
            "OR b.englishName LIKE CONCAT('%', :keyword, '%') " +
            "OR m.name LIKE CONCAT('%', :keyword, '%') " +
            "OR m.title LIKE CONCAT('%', :keyword, '%') " +
            "OR CAST(p.price AS string) LIKE CONCAT('%', :keyword, '%')) " +
            "AND (g.expiresAt > :expiresAt OR (g.expiresAt = :expiresAt AND p.id > :id)) " +
            "ORDER BY g.expiresAt ASC, p.id ASC"
    )
    Slice<Post> findByKeywordWithCursorExpiry(@Param("keyword") String keyword, @Param("expiresAt") LocalDate expiresAt, @Param("id") Long id, Pageable pageable);

    @Modifying
    @Query("UPDATE Post p SET p.isActive = false WHERE p.seller.id = :sellerId AND p.isActive = true")
    int deactivatePostsBySellerId(@Param("sellerId") Long sellerId);

    // 추천 점수 순으로 정렬된 활성 거래글 조회 (첫 페이지)
    @Query("SELECT p FROM Post p " +
            "WHERE p.isActive = true " +
            "ORDER BY " +
            "((CASE WHEN p.price < p.gifticon.menu.price THEN " +
            "    (1.0 + ((p.gifticon.menu.price - p.price) * 2.0 / p.gifticon.menu.price)) " +
            "  ELSE 1.0 END) * " +
            " (CASE WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) >= 30 THEN 1.3 " +
            "       WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) < 3 THEN 0.7 " +
            "       ELSE 1.0 END) * " +
            " (CASE WHEN TIMESTAMPDIFF(HOUR, p.createdAt, CURRENT_TIMESTAMP) <= 24 THEN 1.2 " +
            "       ELSE 1.0 END)) DESC, " +
            "p.createdAt DESC, p.id DESC")
    Slice<Post> findByIsActiveTrueOrderByRecommendationScore(Pageable pageable);

    // 추천 점수 순으로 정렬된 활성 거래글 조회 (cursor 페이지)
    @Query("SELECT p FROM Post p " +
            "WHERE p.isActive = true " +
            "AND (((CASE WHEN p.price < p.gifticon.menu.price THEN " +
            "       (1.0 + ((p.gifticon.menu.price - p.price) * 2.0 / p.gifticon.menu.price)) " +
            "     ELSE 1.0 END) * " +
            "    (CASE WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) >= 30 THEN 1.3 " +
            "          WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) < 3 THEN 0.7 " +
            "          ELSE 1.0 END) * " +
            "    (CASE WHEN TIMESTAMPDIFF(HOUR, p.createdAt, CURRENT_TIMESTAMP) <= 24 THEN 1.2 " +
            "          ELSE 1.0 END)) < :score OR " +
            "   (((CASE WHEN p.price < p.gifticon.menu.price THEN " +
            "       (1.0 + ((p.gifticon.menu.price - p.price) * 2.0 / p.gifticon.menu.price)) " +
            "     ELSE 1.0 END) * " +
            "    (CASE WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) >= 30 THEN 1.3 " +
            "          WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) < 3 THEN 0.7 " +
            "          ELSE 1.0 END) * " +
            "    (CASE WHEN TIMESTAMPDIFF(HOUR, p.createdAt, CURRENT_TIMESTAMP) <= 24 THEN 1.2 " +
            "          ELSE 1.0 END)) = :score AND " +
            "    (p.createdAt < :createdAt OR (p.createdAt = :createdAt AND p.id < :id)))) " +
            "ORDER BY " +
            "((CASE WHEN p.price < p.gifticon.menu.price THEN " +
            "    (1.0 + ((p.gifticon.menu.price - p.price) * 2.0 / p.gifticon.menu.price)) " +
            "  ELSE 1.0 END) * " +
            " (CASE WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) >= 30 THEN 1.3 " +
            "       WHEN DATEDIFF(p.gifticon.expiresAt, CURRENT_DATE) < 3 THEN 0.7 " +
            "       ELSE 1.0 END) * " +
            " (CASE WHEN TIMESTAMPDIFF(HOUR, p.createdAt, CURRENT_TIMESTAMP) <= 24 THEN 1.2 " +
            "       ELSE 1.0 END)) DESC, " +
            "p.createdAt DESC, p.id DESC")
    Slice<Post> findByIsActiveTrueWithCursorRecommendation(@Param("score") double score, @Param("createdAt") LocalDateTime createdAt, @Param("id") Long id, Pageable pageable);
}