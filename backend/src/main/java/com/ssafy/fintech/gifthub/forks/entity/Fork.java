package com.ssafy.fintech.gifthub.forks.entity;

import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "forks")
@EntityListeners(AuditingEntityListener.class)
public class Fork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int offeredPrice;

    @Enumerated(EnumType.STRING)
    private ForkStatus status;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime offerExpiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_user_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    public static Fork createOffer(int offeredPrice, Post post, User buyer) {
        return Fork.builder()
                .offeredPrice(offeredPrice)
                .status(ForkStatus.PENDING)
                .post(post)
                .buyer(buyer)
                .offerExpiresAt(LocalDateTime.now().plusDays(3))
                .build();
    }

    public void accept() {
        this.status = ForkStatus.ACCEPTED;
    }

    public void reject() {
        this.status = ForkStatus.REJECTED;
    }

    public void expire() {
        this.status = ForkStatus.OFFER_EXPIRED;
    }

    public void cancel() {
        this.status = ForkStatus.CANCELLED;
    }

    public boolean isPending() {
        return this.status == ForkStatus.PENDING;
    }
}
