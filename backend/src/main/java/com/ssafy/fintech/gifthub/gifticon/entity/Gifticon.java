package com.ssafy.fintech.gifthub.gifticon.entity;

import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "gifticons")
@EntityListeners(AuditingEntityListener.class)
public class Gifticon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "s3_image_id")
    private S3Image s3Image;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GifticonStatus status;

    @CreatedDate
    @Column(updatable = false, name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false, updatable = false)
    private LocalDate expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id")
    private Menu menu;

    public void makeForSale() {
        if (this.status != GifticonStatus.AVAILABLE) {
            throw CustomException.of(ErrorCode.INVALID_GIFTICON_STATE);
        }
        this.status = GifticonStatus.FOR_SALE;
    }

    public void cancelSale() {
        if (this.status != GifticonStatus.FOR_SALE) {
            throw CustomException.of(ErrorCode.INVALID_GIFTICON_STATE);
        }
        this.status = GifticonStatus.AVAILABLE;
    }

    public void use() {
        if (this.status != GifticonStatus.AVAILABLE) {
            throw CustomException.of(ErrorCode.INVALID_GIFTICON_STATE);
        }
        this.status = GifticonStatus.USED;
    }

    public void transferOwnership(User newOwner) {
        if (this.status != GifticonStatus.FOR_SALE) {
            throw CustomException.of(ErrorCode.INVALID_GIFTICON_STATE);
        }
        this.user = newOwner;
        this.status = GifticonStatus.AVAILABLE;
    }

    public void markAsDeleted() {
        this.status = GifticonStatus.DELETED;
    }
}
