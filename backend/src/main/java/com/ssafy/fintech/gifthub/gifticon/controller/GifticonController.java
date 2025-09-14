package com.ssafy.fintech.gifthub.gifticon.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.api.ApiResponse;
import com.ssafy.fintech.gifthub.ocr.service.OcrService;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.IOException;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gifticons")
public class GifticonController {

    private static final Logger logger = LoggerFactory.getLogger(GifticonController.class);

    private final OcrService ocrService;
    private final S3Service s3Service;

    @PostMapping
    public Mono<?> registerGifticon(@UserId Long userId, @RequestPart("file") MultipartFile file) {

        return ocrService.extractGifticonInfo(file) // 기프티콘 정보 추출
                .doOnNext(ocrDto -> {
                    logger.info("기프티콘 이미지 추출 정보");
                    logger.info("  Title: {}", ocrDto.getTitle());
                    logger.info("  Brand: {}", ocrDto.getBrand());
                    logger.info("  Expires At: {}", ocrDto.getExpiresAt());
                    String brand = ocrDto.getBrand();
                    // s3 저장
                    try {
                        String dirName = "user-" + userId + "/" + brand;
                        String s = s3Service.upload(file, dirName);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .map(ApiResponse::created);
    }
}

