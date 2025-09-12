package com.ssafy.fintech.gifthub.post.repository;

import com.ssafy.fintech.gifthub.post.entity.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Date;

public interface PostRepository extends JpaRepository<Post, Long> {

    Slice<Post> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);
    
    // 커서 기반 페이징 - createdAt 기준
    Slice<Post> findByIsActiveTrueAndCreatedAtLessThanOrderByCreatedAtDesc(LocalDateTime createdAt, Pageable pageable);

    // 브랜드별 조회 - 최신순 (createdAt DESC)
    @Query("SELECT p FROM Post p JOIN p.gifticon g JOIN g.menu m WHERE p.isActive = true AND m.brand.id = :brandId ORDER BY p.createdAt DESC")
    Slice<Post> findByBrandIdAndIsActiveTrueOrderByCreatedAtDesc(@Param("brandId") Long brandId, Pageable pageable);
    
    @Query("SELECT p FROM Post p JOIN p.gifticon g JOIN g.menu m WHERE p.isActive = true AND m.brand.id = :brandId AND p.createdAt < :createdAt ORDER BY p.createdAt DESC")
    Slice<Post> findByBrandIdAndIsActiveTrueAndCreatedAtLessThanOrderByCreatedAtDesc(@Param("brandId") Long brandId, @Param("createdAt") LocalDateTime createdAt, Pageable pageable);

    // 브랜드별 조회 - 가격순 (price ASC)
    @Query("SELECT p FROM Post p JOIN p.gifticon g JOIN g.menu m WHERE p.isActive = true AND m.brand.id = :brandId ORDER BY p.price ASC, p.id DESC")
    Slice<Post> findByBrandIdAndIsActiveTrueOrderByPriceAsc(@Param("brandId") Long brandId, Pageable pageable);
    
    @Query("SELECT p FROM Post p JOIN p.gifticon g JOIN g.menu m WHERE p.isActive = true AND m.brand.id = :brandId AND (p.price > :price OR (p.price = :price AND p.id < :id)) ORDER BY p.price ASC, p.id DESC")
    Slice<Post> findByBrandIdAndIsActiveTrueAndPriceGreaterThanOrderByPriceAsc(@Param("brandId") Long brandId, @Param("price") int price, @Param("id") Long id, Pageable pageable);

    // 브랜드별 조회 - 유효기간순 (expiresAt ASC)
    @Query("SELECT p FROM Post p JOIN p.gifticon g JOIN g.menu m WHERE p.isActive = true AND m.brand.id = :brandId ORDER BY g.expiresAt ASC, p.id DESC")
    Slice<Post> findByBrandIdAndIsActiveTrueOrderByExpiresAtAsc(@Param("brandId") Long brandId, Pageable pageable);
    
    @Query("SELECT p FROM Post p JOIN p.gifticon g JOIN g.menu m WHERE p.isActive = true AND m.brand.id = :brandId AND (g.expiresAt > :expiresAt OR (g.expiresAt = :expiresAt AND p.id < :id)) ORDER BY g.expiresAt ASC, p.id DESC")
    Slice<Post> findByBrandIdAndIsActiveTrueAndExpiresAtGreaterThanOrderByExpiresAtAsc(@Param("brandId") Long brandId, @Param("expiresAt") Date expiresAt, @Param("id") Long id, Pageable pageable);

    // 사용자별 조회 - 최신순 (createdAt DESC)
    Slice<Post> findBySellerIdAndIsActiveTrueOrderByCreatedAtDesc(Long sellerId, Pageable pageable);
    
    Slice<Post> findBySellerIdAndIsActiveTrueAndCreatedAtLessThanOrderByCreatedAtDesc(Long sellerId, LocalDateTime createdAt, Pageable pageable);

    // 사용자별 조회 - 가격순 (price ASC)
    Slice<Post> findBySellerIdAndIsActiveTrueOrderByPriceAsc(Long sellerId, Pageable pageable);
    
    Slice<Post> findBySellerIdAndIsActiveTrueAndPriceGreaterThanOrderByPriceAsc(Long sellerId, int price, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.isActive = true AND p.seller.id = :sellerId AND (p.price > :price OR (p.price = :price AND p.id < :id)) ORDER BY p.price ASC, p.id DESC")
    Slice<Post> findBySellerIdAndIsActiveTrueAndPriceGreaterThanOrEqualOrderByPriceAsc(@Param("sellerId") Long sellerId, @Param("price") int price, @Param("id") Long id, Pageable pageable);

    // 사용자별 조회 - 유효기간순 (expiresAt ASC)  
    @Query("SELECT p FROM Post p JOIN p.gifticon g WHERE p.isActive = true AND p.seller.id = :sellerId ORDER BY g.expiresAt ASC, p.id DESC")
    Slice<Post> findBySellerIdAndIsActiveTrueOrderByExpiresAtAsc(@Param("sellerId") Long sellerId, Pageable pageable);
    
    @Query("SELECT p FROM Post p JOIN p.gifticon g WHERE p.isActive = true AND p.seller.id = :sellerId AND (g.expiresAt > :expiresAt OR (g.expiresAt = :expiresAt AND p.id < :id)) ORDER BY g.expiresAt ASC, p.id DESC")
    Slice<Post> findBySellerIdAndIsActiveTrueAndExpiresAtGreaterThanOrderByExpiresAtAsc(@Param("sellerId") Long sellerId, @Param("expiresAt") Date expiresAt, @Param("id") Long id, Pageable pageable);

}
