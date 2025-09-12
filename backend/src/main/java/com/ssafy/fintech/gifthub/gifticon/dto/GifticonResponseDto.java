package com.ssafy.fintech.gifthub.gifticon.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.Date;

@Getter
@Builder
public class GifticonResponseDto {
    private Long id;
    private String imageUrl;
    private String brand;
    private String title;
    private Date expiresAt;
}
