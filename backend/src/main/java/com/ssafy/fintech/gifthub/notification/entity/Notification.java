package com.ssafy.fintech.gifthub.notification.entity;

import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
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
@Table(name = "notifications")
@EntityListeners(AuditingEntityListener.class)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(name = "is_read", nullable = false)
    private boolean isRead;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_user_id", nullable = false)
    private User recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fork_id")
    private Fork fork;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gifticon_id")
    private Gifticon gifticon;

    public static Notification of(String title, String body, NotificationType type,
                                  User recipient, Post post, Fork fork) {
        return of(title, body, type, recipient, post, fork, null);
    }

    public static Notification of(String title, String body, NotificationType type,
                                  User recipient, Post post, Fork fork, Gifticon gifticon) {
        return Notification.builder()
                .title(title)
                .body(body)
                .type(type)
                .recipient(recipient)
                .post(post)
                .fork(fork)
                .gifticon(gifticon)
                .isRead(false)
                .build();
    }

    public void markAsRead() {
        this.isRead = true;
    }
}