package com.ssafy.fintech.gifthub.gifticon.controller;

import com.ssafy.fintech.gifthub.gifticon.dto.GifticonDto;
import com.ssafy.fintech.gifthub.gifticon.dto.GifticonStatusCountResponseDto;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.gifticon.service.GifticonService;
import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.ocr.service.OcrService;
import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.s3image.service.S3ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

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
    public Mono<ResponseEntity<ApiResponse<Void>>> registerGifticon(@UserId Long userId, @RequestPart("file") MultipartFile file) {
        return ocrService.extractGifticonInfo(file) // 기프티콘 정보 추출
            .flatMap(ocrDto -> Mono.fromCallable(() -> {
                log.info("기프티콘 추출 정보: {}", ocrDto);

                // S3에 이미지 업로드
                String dirName = "user-" + userId + "/" + ocrDto.getBrand();
                S3UploadDto s3Info = s3Service.upload(file, dirName);
                log.info("S3 이미지 저장 성공, URL = {}", s3Info.getFileUrl());

                S3Image s3Image = S3Image.create(s3Info.getBucket(), s3Info.getS3Key());

                // Gifticon 저장
                gifticonService.saveGifticon(ocrDto, userId, s3Image);
                return s3Info;
            }).subscribeOn(Schedulers.boundedElastic()))
            .thenReturn(ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "기프티콘 등록에 성공하였습니다.", null)));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<GifticonStatusCountResponseDto>> getGifticonCountsByStatus(@UserId Long userId) {
        GifticonStatusCountResponseDto gifticonStatusCountResponseDto = gifticonService.getGifticonCountsByStatus(userId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "기프티콘 상태별 개수 조회 성공", gifticonStatusCountResponseDto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<SliceResponseDto<GifticonDto>>> getGifticons(
            @UserId Long userId,
            @RequestParam(name = "status") String statusString,
            @RequestParam(name = "cursor", required = false) String cursor,
            @RequestParam(name = "limit", required = false, defaultValue = "10") int limit) {
        GifticonStatus status = GifticonStatus.from(statusString);
        SliceResponseDto<GifticonDto> sliceResponseDto = gifticonService.getGifticons(userId, cursor, limit, status);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "기프티콘 목록 조회에 성공하였습니다.", sliceResponseDto));
    }

    @GetMapping("/brand")
    public ResponseEntity<ApiResponse<List<GifticonDto>>> getMyGifticonsByBrand(
            @UserId Long userId,
            @RequestParam(name = "brand") String brandName) {
        List<GifticonDto> gifticonDtos = gifticonService.getMyGifticonsByBrand(userId, brandName);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "특정 브랜드의 내가 가진 기프티콘 목록 조회에 성공했습니다.", gifticonDtos));
    }
}
