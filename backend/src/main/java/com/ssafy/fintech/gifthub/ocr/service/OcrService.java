package com.ssafy.fintech.gifthub.ocr.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.gifthub.brand.dto.BrandMenuQueryDto;
import com.ssafy.fintech.gifthub.brand.repository.BrandRepository;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.global.service.RedisService;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.ocr.dto.OcrRequestDto;
import com.ssafy.fintech.gifthub.ocr.dto.OcrResponseDto;
import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class OcrService {

    private final WebClient webClient;
    private final S3Service s3Service;
    private final RedisService redisService;
    private final BrandRepository brandRepository;

    private static final String OPENAI_API_MODEL = "gpt-5-mini";

    public Mono<GifticonOcrDto> extractGifticonInfo(MultipartFile file) {
        log.info("기프티콘 OCR 분석 시작 - 파일명: {}, 크기: {} bytes", file.getOriginalFilename(), file.getSize());

        // 1. 임시 파일 S3 업로드
        String dirName = "ocr-temp";
        S3UploadDto s3Info = s3Service.upload(file, dirName);
        String s3Key = s3Info.getS3Key();
        log.info("S3 임시 파일 저장 성공, S3Key = {}", s3Key);

        // 2. OCR 분석 및 파싱 체인
        return Mono.fromCallable(() -> {
                    if (redisService.getBrandMenuDetails().isEmpty()) {
                        List<BrandMenuQueryDto> brandMenuDetails = brandRepository.findBrandMenuDetails();
                        redisService.setBrandMenuDetails(brandMenuDetails);
                        return brandMenuDetails;
                    }
                    return redisService.getBrandMenuDetails();
                })
                .flatMap(brandMenus -> {
                    // 프롬프트 생성
                    StringBuilder systemPrompt = new StringBuilder();
                    systemPrompt.append("너는 제공된 기프티콘 이미지 정보를 분석하여 JSON 객체를 생성하는 전문가야.\n");
                    systemPrompt.append("응답은 오직 JSON으로만 해야 하며, 다른 어떠한 텍스트도 포함하면 안 돼.\n");
                    systemPrompt.append("응답 JSON 안에 포함되는 데이터는 brandId, brandName, menuId, menuTitle, expiresAt 이야 camel case인 것을 명심해\n");
                    systemPrompt.append("내가 다음 기프티콘 정보를 줄 테니 사용처(브랜드, brandName), 메뉴(보통 최상단에 있음, menuTitle), 유효기간(expiresAt)를 추출하고\n");
                    systemPrompt.append("expiresAt을 yyyy-mm-dd(java LocalDate) 형식으로 데이터를 추가해서 응답해\n");
                    systemPrompt.append("주어진 기프티콘 중에서 가장 유사한 것 하나를 선택해야 하는 것을 명심해.");
                    systemPrompt.append("만약 기프티콘을 찾지 못했으면 빈 객체를 반환해");

                    for (BrandMenuQueryDto brandMenu : brandMenus) {
                        systemPrompt.append(brandMenu.toString());
                        systemPrompt.append("\n");
                    }

                    String presignedUrl = s3Service.getPresignedUrl(s3Info.getBucket(), s3Key);
                    OcrRequestDto requestDto = buildRequest(systemPrompt.toString(), presignedUrl);

                    return webClient.post()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(requestDto)
                            .retrieve()
                            .bodyToMono(OcrResponseDto.class)
                            .onErrorMap(e -> {
                                log.error("External OCR API call failed: {}", e.getMessage());
                                return CustomException.of(ErrorCode.EXTERNAL_OCR_API_ERROR);
                            });
                })
                .flatMap(response -> {
                    try {
                        log.info("OCR 토큰 사용량: {}", response.getUsage());
                        String content = response.getChoices().get(0).getMessage().getContent();
                        ObjectMapper localObjectMapper = new ObjectMapper();
                        GifticonOcrDto gifticonOcrDto = localObjectMapper.readValue(content, GifticonOcrDto.class);
                        log.info("기프티콘 추출 정보 = {}", gifticonOcrDto);
                        if (!isValidOcrDto(gifticonOcrDto)) {
                            log.info("invalid ocr result");
                            return Mono.error(CustomException.of(ErrorCode.OCR_FAILED));
                        }
                        return Mono.just(gifticonOcrDto);
                    } catch (Exception e) {
                        return Mono.error(new RuntimeException("Failed to parse OCR response", e));
                    }
                })
                .doFinally(signalType -> {
                    log.info("OCR 분석 완료, 임시 파일 삭제: {}", s3Key);
                    s3Service.deleteFile(s3Key);
                })
                .onErrorMap(IOException.class, e -> new RuntimeException("Failed to process file", e));
    }

    private boolean isValidOcrDto(GifticonOcrDto dto) {
        if (dto == null || dto.brandId() == null || dto.brandName() == null ||
                dto.menuTitle() == null || dto.menuId() == null || dto.expiresAt() == null ||
                dto.brandName().isBlank() || dto.menuTitle().isBlank() || dto.expiresAt().isBlank()) {
            return false;
        }
        return true;
    }

    private OcrRequestDto buildRequest(String systemPrompt, String imageUrl) {

        // User Message Content
        OcrRequestDto.Content textContent = OcrRequestDto.Content.builder()
                .type("text")
                .text("이 이미지를 분석하고 기프티콘 정보를 JSON으로 알려줘.")
                .build();

        OcrRequestDto.ImageUrl image = OcrRequestDto.ImageUrl.builder()
                .url(imageUrl)
                .build();

        OcrRequestDto.Content imageContent = OcrRequestDto.Content.builder()
                .type("image_url")
                .imageUrl(image)
                .build();

        List<OcrRequestDto.Content> userContent = List.of(textContent, imageContent);

        // System Message
        OcrRequestDto.Message systemMessage = OcrRequestDto.Message.builder()
                .role("system")
                .content(systemPrompt)
                .build();

        // User Message
        OcrRequestDto.Message userMessage = OcrRequestDto.Message.builder()
                .role("user")
                .content(userContent)
                .build();

        OcrRequestDto.ResponseFormat responseFormat = OcrRequestDto.ResponseFormat.builder()
                .type("json_object")
                .build();

        return OcrRequestDto.builder()
                .model(OPENAI_API_MODEL)
                .messages(List.of(systemMessage, userMessage))
                .responseFormat(responseFormat)
                .build();
    }

}