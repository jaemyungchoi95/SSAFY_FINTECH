package com.ssafy.fintech.gifthub.gifticon.service;

import com.ssafy.fintech.gifthub.gifticon.dto.GifticonDto;
import com.ssafy.fintech.gifthub.gifticon.dto.GifticonStatusCountResponseDto;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

public interface GifticonService {
    void saveGifticon(@NotNull GifticonOcrDto ocrDto, @NotNull Long userId, @NotNull S3Image s3Image);
    GifticonStatusCountResponseDto getGifticonCountsByStatus(@NotNull Long userId);
    SliceResponseDto<GifticonDto> getGifticons(Long userId, @Nullable String cursor, @NotNull int limit, @NotNull GifticonStatus status);
}

