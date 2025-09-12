package com.ssafy.fintech.gifthub.gifticon.controller;

import com.ssafy.fintech.gifthub.global.api.ApiResponse;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.ocr.service.OcrService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gifticons")
public class GifticonController {

    private static final Logger logger = LoggerFactory.getLogger(GifticonController.class);

    private final OcrService ocrService;

    @PostMapping
    public Mono<ApiResponse<GifticonOcrDto>> registerGifticon(@RequestPart("file") MultipartFile file) {
        return ocrService.extractGifticonInfo(file)
                .doOnNext(ocrDto -> {
                    // 로깅
                    logger.info("Extracted Gifticon Info:");
                    logger.info("  Title: {}", ocrDto.getTitle());
                    logger.info("  Brand: {}", ocrDto.getBrand());
                    logger.info("  Expires At: {}", ocrDto.getExpiresAt());
                })
                .map(ApiResponse::created);
    }
}

