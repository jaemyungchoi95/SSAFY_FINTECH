package com.ssafy.fintech.gifthub.forks.repository;

import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.forks.entity.ForkStatus;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.user.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ForkRepository extends JpaRepository<Fork, Long> {

    /**
     * 특정 포스트의 모든 PENDING 상태 제안 조회
     */
    List<Fork> findByPostAndStatus(Post post, ForkStatus status);

    /**
     * 특정 구매자의 제안 조회 (커서 기반 - 최신순)
     */
    @Query("SELECT f FROM Fork f WHERE f.buyer = :buyer " +
           "AND (:createdAt IS NULL OR f.createdAt < :createdAt OR " +
           "(f.createdAt = :createdAt AND f.id < :id)) " +
           "ORDER BY f.createdAt DESC, f.id DESC")
    List<Fork> findByBuyerWithCursor(@Param("buyer") User buyer,
                                    @Param("createdAt") LocalDateTime createdAt,
                                    @Param("id") Long id,
                                    Pageable pageable);

    /**
     * 만료 시간이 지난 PENDING 상태 제안들 조회 (자동 만료 처리용)
     */
    @Query("SELECT f " +
            "FROM Fork f " +
            "WHERE f.status = 'PENDING' AND f.offerExpiresAt < CURRENT_TIMESTAMP")
    List<Fork> findPendingOffers();

    /**
     * 특정 포스트에서 특정 구매자가 이미 제안한 적이 있는지 확인
     */
    boolean existsByPostAndBuyerAndStatus(Post post, User buyer, ForkStatus status);

    /**
     * 특정 구매자의 모든 PENDING 상태 제안을 CANCELLED로 변경
     */
    @Modifying
    @Query("UPDATE Fork f SET f.status = 'CANCELLED' WHERE f.buyer.id = :buyerId AND f.status = 'PENDING'")
    int cancelForksByBuyerId(@Param("buyerId") Long buyerId);

    /**
     * 특정 판매자의 게시글에 대한 모든 PENDING 상태 제안을 CANCELLED로 변경
     */
    @Modifying
    @Query("UPDATE Fork f SET f.status = 'CANCELLED' WHERE f.post.seller.id = :sellerId AND f.status = 'PENDING'")
    int cancelForksBySellerId(@Param("sellerId") Long sellerId);

    /**
     * 특정 게시글의 모든 PENDING 상태 제안을 CANCELLED로 변경 (즉시구매 시 사용)
     */
    @Modifying
    @Query("UPDATE Fork f SET f.status = 'CANCELLED' WHERE f.post.id = :postId AND f.status = 'PENDING'")
    int cancelForksByPostId(@Param("postId") Long postId);

}