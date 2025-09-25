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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gifticons")
@Tag(name = "Gifticon", description = "기프티콘 관리 API")
public class GifticonController {

    private final OcrService ocrService;
    private final S3Service s3Service;
    private final S3ImageService s3ImageService;
    private final GifticonService gifticonService;

    @Operation(summary = "기프티콘 등록", description = "이미지 업로드 후 OCR을 통해 기프티콘 정보를 추출하여 등록합니다.")
    @PostMapping
    public Mono<ResponseEntity<ApiResponse<Map<String, Long>>>> registerGifticon(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "기프티콘 이미지 파일", required = true)
            @RequestPart("file") MultipartFile file) {
        return ocrService.extractGifticonInfo(file) // 기프티콘 정보 추출
                .flatMap(ocrDto -> Mono.fromCallable(() -> {
                    // S3에 이미지 업로드
                    String dirName = "user-" + userId + "/" + ocrDto.brandName();
                    S3UploadDto s3Info = s3Service.upload(file, dirName);
                    log.info("S3 이미지 저장 성공, URL = {}", s3Info.getFileUrl());
                    S3Image s3Image = S3Image.create(s3Info.getBucket(), s3Info.getS3Key());
                    // Gifticon 저장
                    try {
                        return gifticonService.saveGifticon(ocrDto, userId, s3Image);
                    } catch (Exception e) {
                        s3Service.deleteFile(s3Image.getS3Key());
                        throw e;
                    }
                }).subscribeOn(Schedulers.boundedElastic()))
                .map(savedGifticon -> ResponseEntity.ok(ApiResponse.of(
                        HttpStatus.OK,
                        "기프티콘 등록에 성공하였습니다.",
                        Map.of("gifticonId", savedGifticon.getId())
                )));
    }

    @Operation(summary = "기프티콘 상태별 개수 조회", description = "사용자의 기프티콘을 상태별로 개수를 조회합니다.")
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<GifticonStatusCountResponseDto>> getGifticonCountsByStatus(
            @Parameter(hidden = true) @UserId Long userId) {
        GifticonStatusCountResponseDto gifticonStatusCountResponseDto = gifticonService.getGifticonCountsByStatus(userId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "기프티콘 상태별 개수 조회 성공", gifticonStatusCountResponseDto));
    }

    @Operation(summary = "기프티콘 목록 조회", description = "사용자의 기프티콘을 상태별로 페이징하여 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<SliceResponseDto<GifticonDto>>> getGifticons(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "기프티콘 상태 (AVAILABLE, FOR_SALE, USED, EXPIRED)", required = true)
            @RequestParam(name = "status") String statusString,
            @Parameter(description = "페이징을 위한 커서 토큰")
            @RequestParam(name = "cursor", required = false) String cursor,
            @Parameter(description = "조회할 기프티콘 개수 (기본값: 10)")
            @RequestParam(name = "limit", required = false, defaultValue = "10") int limit) {
        GifticonStatus status = GifticonStatus.from(statusString);
        SliceResponseDto<GifticonDto> sliceResponseDto = gifticonService.getGifticons(userId, cursor, limit, status);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "기프티콘 목록 조회에 성공하였습니다.", sliceResponseDto));
    }

    @Operation(summary = "브랜드별 기프티콘 조회", description = "특정 브랜드의 사용자 기프티콘 목록을 조회합니다.")
    @GetMapping("/brand")
    public ResponseEntity<ApiResponse<List<GifticonDto>>> getMyGifticonsByBrand(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "브랜드명", required = true)
            @RequestParam(name = "brand") String brandName) {
        List<GifticonDto> gifticonDtos = gifticonService.getMyGifticonsByBrand(userId, brandName);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "특정 브랜드의 내가 가진 기프티콘 목록 조회에 성공했습니다.", gifticonDtos));
    }
        
    @Operation(summary = "기프티콘 사용", description = "기프티콘을 사용 처리합니다.")
    @PostMapping("/use")
    public ResponseEntity<ApiResponse<Void>> useGifticon(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "기프티콘 아이디", required = true)
            @RequestParam("gifticonId") String gifticonId) {
        gifticonService.useGifticon(gifticonId, userId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "기프티콘이 사용되었습니다.", null));
    }
}
