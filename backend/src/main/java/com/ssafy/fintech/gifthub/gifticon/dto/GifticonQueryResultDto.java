package com.ssafy.fintech.gifthub.gifticon.dto;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class GifticonQueryResultDto {
    private final Long gifticonId;
    private final Long postId;
    private final String bucket;
    private final String s3Key;
    private final String brand;
    private final String title;
    private final LocalDate expiresAt;
    private final LocalDateTime createdAt;

    // Constructor for 'available' and 'used'
    public GifticonQueryResultDto(Long gifticonId, String bucket, String s3Key, String brand, String title, LocalDate expiresAt) {
        this.gifticonId = gifticonId;
        this.bucket = bucket;
        this.s3Key = s3Key;
        this.brand = brand;
        this.title = title;
        this.expiresAt = expiresAt;
        this.postId = null;
        this.createdAt = null;
    }

    // Constructor for 'for_sale'
    public GifticonQueryResultDto(Long gifticonId, Long postId, String bucket, String s3Key, String brand, String title, LocalDate expiresAt, LocalDateTime createdAt) {
        this.gifticonId = gifticonId;
        this.postId = postId;
        this.bucket = bucket;
        this.s3Key = s3Key;
        this.brand = brand;
        this.title = title;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }
}
