package com.ssafy.fintech.gifthub.post.entity;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "posts")
@EntityListeners(AuditingEntityListener.class)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false, columnDefinition = "BIT(1)")
    private boolean isActive;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime modifiedAt;

    @Column(nullable = false)
    private int totalOfferedPrice;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gifticon_id", nullable = false, unique = true)
    private Gifticon gifticon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_user_id", nullable = false)
    private User seller;

    public static Post of(int price, User user, Gifticon gifticon) {
        return Post.builder()
                .price(price)
                .isActive(true)
                .totalOfferedPrice(0)
                .seller(user)
                .gifticon(gifticon)
                .build();
    }

    public void updatePrice(int newPrice) {
        this.price = newPrice;
    }

    public void markAsSold() {
        this.isActive = false;
    }

    public void addOfferedPrice(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("추가할 금액은 0보다 커야 합니다.");
        }
        this.totalOfferedPrice += amount;
    }

    public void deductOfferedPrice(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("차감할 금액은 0보다 커야 합니다.");
        }
        if (this.totalOfferedPrice < amount) {
            throw new IllegalArgumentException("에스크로 잔액이 부족합니다.");
        }
        this.totalOfferedPrice -= amount;
    }

    public int getEscrowBalance() {
        return this.totalOfferedPrice;
    }

    public void validateEscrowBalance() {
        if (this.totalOfferedPrice < 0) {
            throw new IllegalStateException("에스크로 잔액이 음수가 될 수 없습니다: " + this.totalOfferedPrice);
        }
    }
}