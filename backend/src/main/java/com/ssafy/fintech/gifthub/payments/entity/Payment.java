package com.ssafy.fintech.gifthub.payments.entity;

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
@Table(name = "payments")
@EntityListeners(AuditingEntityListener.class)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int finalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentType type;

    @CreatedDate
    private LocalDateTime createdAt;

    // 필수 추가: Post와의 관계
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    // 개선: User 엔티티와 직접 관계
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_user_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_user_id", nullable = false)
    private User buyer;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fork_id")
    private com.ssafy.fintech.gifthub.forks.entity.Fork fork;

    public static Payment startOfPaymentInstance (int finalPrice, Post post, User seller, User buyer) {
        return Payment.builder()
                .finalPrice(finalPrice)
                .status(PaymentStatus.PENDING)
                .type(PaymentType.INSTANCE)
                .post(post)
                .seller(seller)
                .buyer(buyer)
                .build();

    }

    public static Payment startOfPaymentOffer(int finalPrice, Post post, User seller, User buyer) {
        return Payment.builder()
                .finalPrice(finalPrice)
                .status(PaymentStatus.PENDING)
                .type(PaymentType.OFFER)
                .post(post)
                .seller(seller)
                .buyer(buyer)
                .build();
    }

    public static Payment completeOfferPayment(com.ssafy.fintech.gifthub.forks.entity.Fork fork) {
        return Payment.builder()
                .finalPrice(fork.getOfferedPrice())
                .status(PaymentStatus.APPROVED)
                .type(PaymentType.OFFER)
                .post(fork.getPost())
                .seller(fork.getPost().getSeller())
                .buyer(fork.getBuyer())
                .fork(fork)
                .build();
    }

    public void approve() {
        this.status = PaymentStatus.APPROVED;
    }

    public void fail() {
        this.status = PaymentStatus.CANCELED;
    }

    public void cancel() {
        this.status = PaymentStatus.CANCELED;
    }
}
