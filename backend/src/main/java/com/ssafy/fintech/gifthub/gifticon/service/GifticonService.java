package com.ssafy.fintech.gifthub.gifticon.service;

import com.ssafy.fintech.gifthub.gifticon.dto.GifticonDto;
import com.ssafy.fintech.gifthub.gifticon.dto.GifticonStatusCountResponseDto;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;

import java.util.List;

public interface GifticonService {
    Gifticon saveGifticon(GifticonOcrDto ocrDto, Long userId, S3Image s3Image);
    GifticonStatusCountResponseDto getGifticonCountsByStatus(Long userId);
    SliceResponseDto<GifticonDto> getGifticons(Long userId, String cursor, int limit, GifticonStatus status);
    List<GifticonDto> getMyGifticonsByBrand(Long userId, String brandName);
    void useGifticon(String gifticonId, Long userId);
}

