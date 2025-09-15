package com.ssafy.fintech.gifthub.gifticon.service;

import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;

public interface GifticonService {
    void saveGifticon(GifticonOcrDto ocrDto, Long userId, S3Image s3Image);
    Long getTotalGifticonCount(Long userId);
}
