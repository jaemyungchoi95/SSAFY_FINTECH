package com.ssafy.fintech.gifthub.gifticon.controller;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.service.GifticonService;
import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.ocr.service.OcrService;
import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.s3image.service.S3ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    private final OcrService ocrService;
    private final S3Service s3Service;
    private final S3ImageService s3ImageService;
    private final GifticonService gifticonService;

    @PostMapping
    public Mono<ApiResponse<Gifticon>> registerGifticon(@UserId Long userId, @RequestPart("file") MultipartFile file) {
        return ocrService.extractGifticonInfo(file)
            .flatMap(ocrDto -> {
                log.debug("기프티콘 추출 정보: {}", ocrDto);

                try {
                    // S3에 이미지 업로드
                    String dirName = "user-" + userId + "/" + ocrDto.getBrand();
                    S3UploadDto s3Info = s3Service.upload(file, dirName);
                    log.debug("S3 이미지 저장 성공, URL = {}", s3Info.getFileUrl());

                    // S3Image 엔티티 생성 및 저장
                    S3Image s3Image = S3Image.create(s3Info.getBucket(), s3Info.getS3Key());
                    S3Image savedS3Image = s3ImageService.save(s3Image);

                    // Gifticon 저장
                    Gifticon savedGifticon = gifticonService.saveGifticon(ocrDto, userId, savedS3Image);
                    if (savedGifticon == null) {
                        return Mono.error(CustomException.of(ErrorCode.BRAND_TITLE_NOT_MATCHED));
                    }
                    return Mono.just(savedGifticon);

                } catch (IOException e) {
                    return Mono.error(new RuntimeException("S3 업로드에 실패했습니다.", e));
                }
            })
            .map(ApiResponse::created);
    }
}
