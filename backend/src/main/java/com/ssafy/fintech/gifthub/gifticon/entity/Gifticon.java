package com.ssafy.fintech.gifthub.gifticon.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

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

    private String title;

    @Enumerated(EnumType.STRING)
    private GifticonStatus status;

    @CreatedDate
    @Column(updatable = false, name = "created_at", nullable = false)
    private Date createdAt;

    @Column(nullable = false, updatable = false)
    private Date expiresAt;
}
