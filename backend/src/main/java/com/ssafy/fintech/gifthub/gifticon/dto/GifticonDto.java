package com.ssafy.fintech.gifthub.gifticon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class GifticonDto {
    private Long gifticonId;
    private Long postId;
    private String imageUrl;
    private String brand;
    private String title;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate expiresAt;

    public static GifticonDto from(GifticonQueryResultDto dto, String presignedUrl) {
        return GifticonDto
                .builder()
                .gifticonId(dto.getGifticonId())
                .postId(dto.getPostId())
                .imageUrl(presignedUrl)
                .brand(dto.getBrand())
                .title(dto.getTitle())
                .expiresAt(dto.getExpiresAt())
                .build();
    }
}
