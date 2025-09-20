//package com.ssafy.fintech.gifthub.ocr.service;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.ssafy.fintech.gifthub.global.util.Base64Encoder;
//import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
//import com.ssafy.fintech.gifthub.ocr.dto.OcrRequestDto;
//import com.ssafy.fintech.gifthub.ocr.dto.OcrResponseDto;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.core.publisher.Mono;
//
//import java.io.IOException;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class OcrService {
//
//    private final WebClient webClient;
//    private final ObjectMapper objectMapper;
//    private static final String openaiApiModel = "gpt-5-nano";
//
//    public Mono<GifticonOcrDto> extractGifticonInfo(MultipartFile file) {
//        return Mono.fromCallable(() -> Base64Encoder.encode(file))
//                .flatMap(encodedString -> {
//                    OcrRequestDto requestDto = buildRequest(encodedString);
//                    return webClient.post()
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .bodyValue(requestDto)
//                            .retrieve()
//                            .bodyToMono(OcrResponseDto.class);
//                })
//                .flatMap(response -> {
//                    try {
//                        String content = response.getChoices().get(0).getMessage().getContent();
//                        GifticonOcrDto gifticonOcrDto = objectMapper.readValue(content, GifticonOcrDto.class);
//                        return Mono.just(gifticonOcrDto);
//                    } catch (Exception e) {
//                        return Mono.error(new RuntimeException("Failed to parse OCR response", e));
//                    }
//                })
//                .onErrorMap(IOException.class, e -> new RuntimeException("Failed to encode file", e));
//    }
//
//    private OcrRequestDto buildRequest(String imageUrl) {
//        String systemPrompt = "너는 제공된 기프티콘 이미지 정보를 분석하여 JSON 객체를 생성하는 전문가야. 응답은 오직 JSON으로만 해야 하며, 다른 어떠한 텍스트도 포함하면 안 돼.\n\n" +
//                "브랜드 식별 가이드:\n" +
//                "- 스타벅스: 스타벅스 로고, 'STARBUCKS' 텍스트\n" +
//                "- 투썸플레이스: 투썸플레이스 로고, 'A TWOSOME PLACE' 텍스트\n" +
//                "- 메가MGC커피: 메가커피 로고, 'MEGA' 텍스트\n" +
//                "- 파리바게트/파리크라상: 파리바게트 로고, 'PARIS BAGUETTE' 텍스트\n" +
//                "- 배스킨라빈스: 배스킨라빈스 로고, 'Baskin Robbins' 텍스트\n" +
//                "- CU: CU 로고, 'CU' 편의점 브랜딩\n" +
//                "- GS25: GS25 로고, 'GS25' 편의점 브랜딩\n" +
//                "- 배달의민족 APP: 배달의민족 로고, '배민' 텍스트\n\n" +
//                "브랜드별 정확한 title 매핑:\n" +
//                "1. 스타벅스 기프티콘:\n" +
//                "   - 달콤한 가나슈 관련 → {\"title\": \"[스타벅스] 스타벅스 달콤한 가나슈 세트\", \"brand\": \"스타벅스\"}\n" +
//                "   - 시원하게 함께 관련 → {\"title\": \"[스타벅스]시원하게함께(ICE)\", \"brand\": \"스타벅스\"}\n\n" +
//                "2. 투썸플레이스 기프티콘:\n" +
//                "   - 아메리카노 관련 → {\"title\": \"아이스 카페 아메리카노 T\", \"brand\": \"투썸플레이스\"}\n" +
//                "   - 초콜릿 관련 → {\"title\": \"아이스 시그니처 초콜릿 T\", \"brand\": \"투썸플레이스\"}\n\n" +
//                "3. 메가MGC커피 기프티콘:\n" +
//                "   - 아이스 아메리카노 → {\"title\": \"[메가MGC커피] (ICE)아메리카노\", \"brand\": \"메가MGC커피\"}\n" +
//                "   - 핫 아메리카노 → {\"title\": \"[메가MGC커피] (HOT)아메리카노\", \"brand\": \"메가MGC커피\"}\n\n" +
//                "4. 파리바게트/파리크라상:\n" +
//                "   - 아메리카노 R → {\"title\": \"아이스 아메리카노(R)\", \"brand\": \"파리바게트\"}\n\n" +
//                "5. 배스킨라빈스:\n" +
//                "   - 더블레귤러 → {\"title\": \"더블레귤러 아이스크림\", \"brand\": \"배스킨라빈스\"}\n" +
//                "   - 싱글킹 → {\"title\": \"싱글킹 아이스크림\", \"brand\": \"배스킨라빈스\"}\n\n" +
//                "6. GS25:\n" +
//                "   - 5천원 상품권 → {\"title\": \"[GS25] GS25 5천원\", \"brand\": \"GS25\"}\n\n" +
//                "허용된 브랜드: [\"스타벅스\", \"투썸플레이스\", \"배달의민족 APP\", \"CU(일부매장 제외)\", \"메가MGC커피\", \"파리바게트/파리크라상\", \"GS25 편의점(일부매장제외)\", \"배스킨라빈스\"]\n" +
//                "정확한 title 목록: [\"[스타벅스] 스타벅스 달콤한 가나슈 세트\", \"[스타벅스]시원하게함께(ICE)\", \"아이스 카페 아메리카노 T\", \"아이스 시그니처 초콜릿 T\", \"[메가MGC커피] (ICE)아메리카노\", \"[메가MGC커피] (HOT)아메리카노\", \"아이스 아메리카노(R)\", \"더블레귤러 아이스크림\", \"싱글킹 아이스크림\", \"[GS25] GS25 5천원\"]\n" +
//                "유효기간은 이미지에서 읽어서 YYYY-MM-DD 형식으로 변환하세요.";
//
//        // User Message Content
//        OcrRequestDto.Content textContent = OcrRequestDto.Content.builder()
//                .type("text")
//                .text("이 이미지를 분석하고 기프티콘 정보를 JSON으로 알려줘.")
//                .build();
//
//        OcrRequestDto.ImageUrl image = OcrRequestDto.ImageUrl.builder().url(imageUrl).build();
//        OcrRequestDto.Content imageContent = OcrRequestDto.Content.builder()
//                .type("image_url")
//                .imageUrl(image)
//                .build();
//
//        List<OcrRequestDto.Content> userContent = List.of(textContent, imageContent);
//
//        // System Message
//        OcrRequestDto.Message systemMessage = OcrRequestDto.Message.builder()
//                .role("system")
//                .content(systemPrompt)
//                .build();
//
//        // User Message
//        OcrRequestDto.Message userMessage = OcrRequestDto.Message.builder()
//                .role("user")
//                .content(userContent)
//                .build();
//
//        OcrRequestDto.ResponseFormat responseFormat = OcrRequestDto.ResponseFormat.builder().type("json_object").build();
//
//        return OcrRequestDto.builder()
//                .model(openaiApiModel)
//                .messages(List.of(systemMessage, userMessage))
//                .responseFormat(responseFormat)
//                .build();
//    }
//}

package com.ssafy.fintech.gifthub.ocr.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.gifthub.global.util.Base64Encoder;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.ocr.dto.OcrRequestDto;
import com.ssafy.fintech.gifthub.ocr.dto.OcrResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class OcrService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    // 상수 정의
    private static final String OPENAI_API_MODEL = "gpt-5-nano";
    private static final String CONTENT_TYPE_TEXT = "text";
    private static final String CONTENT_TYPE_IMAGE = "image_url";
    private static final String DEFAULT_ANALYSIS_MESSAGE = "이 이미지를 분석하고 기프티콘 정보를 JSON으로 알려줘.";
    private static final String RESPONSE_FORMAT_JSON = "json_object";

    // 허용된 브랜드 목록
    private static final Set<String> ALLOWED_BRANDS = Set.of(
            "스타벅스", "투썸플레이스", "배달의민족 APP", "CU(일부매장 제외)",
            "메가MGC커피", "파리바게트/파리크라상", "GS25 편의점(일부매장제외)", "배스킨라빈스"
    );

    // 브랜드 식별 가이드
    private static final Map<String, String> BRAND_IDENTIFIERS = Map.of(
            "스타벅스", "스타벅스 로고, 'STARBUCKS' 텍스트",
            "투썸플레이스", "투썸플레이스 로고, 'A TWOSOME PLACE' 텍스트",
            "메가MGC커피", "메가커피 로고, 'MEGA' 텍스트",
            "파리바게트/파리크라상", "파리바게트 로고, 'PARIS BAGUETTE' 텍스트",
            "배스킨라빈스", "배스킨라빈스 로고, 'Baskin Robbins' 텍스트",
            "CU", "CU 로고, 'CU' 편의점 브랜딩",
            "GS25", "GS25 로고, 'GS25' 편의점 브랜딩",
            "배달의민족 APP", "배달의민족 로고, '배민' 텍스트"
    );

    public Mono<GifticonOcrDto> extractGifticonInfo(MultipartFile file) {
        log.info("기프티콘 OCR 분석 시작 - 파일명: {}, 크기: {} bytes",
                file.getOriginalFilename(), file.getSize());

        return validateFile(file)
                .flatMap(validFile -> Mono.fromCallable(() -> Base64Encoder.encode(validFile)))
                .flatMap(this::callOcrApi)
                .flatMap(this::parseAndValidateResponse)
                .doOnSuccess(result -> log.info("OCR 분석 완료 - 브랜드: {}, 상품: {}",
                        result.getBrand(), result.getTitle()))
                .doOnError(error -> log.error("OCR 분석 실패 - 파일: {}",
                        file.getOriginalFilename(), error))
                .onErrorMap(IOException.class, e ->
                        new RuntimeException("파일 인코딩 실패: " + e.getMessage(), e));
    }

    private Mono<MultipartFile> validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Mono.error(new IllegalArgumentException("파일이 비어있습니다"));
        }

        if (file.getSize() > 10 * 1024 * 1024) { // 10MB 제한
            return Mono.error(new IllegalArgumentException("파일 크기가 너무 큽니다 (최대 10MB)"));
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Mono.error(new IllegalArgumentException("이미지 파일만 허용됩니다"));
        }

        return Mono.just(file);
    }

    private Mono<OcrResponseDto> callOcrApi(String encodedString) {
        try {
            OcrRequestDto requestDto = buildRequest(encodedString);

            return webClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestDto)
                    .retrieve()
                    .bodyToMono(OcrResponseDto.class)
                    .timeout(java.time.Duration.ofSeconds(30))
                    .onErrorMap(Exception.class, e ->
                            new RuntimeException("OCR API 호출 실패: " + e.getMessage(), e));
        } catch (Exception e) {
            return Mono.error(new RuntimeException("OCR 요청 생성 실패: " + e.getMessage(), e));
        }
    }

    private Mono<GifticonOcrDto> parseAndValidateResponse(OcrResponseDto response) {
        return Mono.fromCallable(() -> {
            try {
                // 응답 유효성 검사
                if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                    throw new RuntimeException("OCR API 응답이 비어있습니다");
                }

                String content = response.getChoices().get(0).getMessage().getContent();
                if (content == null || content.trim().isEmpty()) {
                    throw new RuntimeException("OCR 분석 결과가 비어있습니다");
                }

                // 새로운 ObjectMapper 생성 (프로젝트 설정과 독립적)
                ObjectMapper tempMapper = new ObjectMapper();
                tempMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                tempMapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, false);

                // JSON 파싱
                GifticonOcrDto dto = tempMapper.readValue(content.trim(), GifticonOcrDto.class);

                // expiryDate가 없으면 수동 파싱 시도
                if (dto.getExpiryDate() == null || dto.getExpiryDate().trim().isEmpty()) {
                    JsonNode jsonNode = tempMapper.readTree(content.trim());
                    String[] possibleFields = {"expiryDate", "expires_at", "expiry_date", "expireDate", "expiresAt"};

                    for (String field : possibleFields) {
                        if (jsonNode.has(field)) {
                            String expiryDate = jsonNode.get(field).asText();
                            if (expiryDate != null && !expiryDate.trim().isEmpty() && !"null".equals(expiryDate)) {
                                dto.setExpiryDate(expiryDate);
                                break;
                            }
                        }
                    }

                    // 여전히 null이면 원본 응답 로그
                    if (dto.getExpiryDate() == null) {
                        log.error("expiryDate 파싱 실패 - 원본 응답: {}", content);
                    }
                }

                // 결과 검증
                validateGifticonDto(dto);

                return dto;

            } catch (Exception e) {
                log.error("OCR 응답 파싱 실패", e);
                throw new RuntimeException("OCR 응답 파싱 실패: " + e.getMessage(), e);
            }
        });
    }

    private void validateGifticonDto(GifticonOcrDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("기프티콘 정보가 null입니다");
        }

        // 필수 필드 검증
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("상품명(title)은 필수입니다");
        }

        if (dto.getBrand() == null || dto.getBrand().trim().isEmpty()) {
            throw new IllegalArgumentException("브랜드(brand)는 필수입니다");
        }

        if (dto.getExpiryDate() == null || dto.getExpiryDate().trim().isEmpty()) {
            throw new IllegalArgumentException("유효기간(expiryDate)은 필수입니다");
        }

        // 브랜드 검증
        if (!ALLOWED_BRANDS.contains(dto.getBrand())) {
            log.warn("허용되지 않은 브랜드 감지: {}", dto.getBrand());
            throw new IllegalArgumentException("허용되지 않은 브랜드입니다: " + dto.getBrand());
        }

        // 날짜 형식 검증
        validateDateFormat(dto.getExpiryDate());

        log.debug("기프티콘 정보 검증 완료 - 브랜드: {}, 상품: {}, 유효기간: {}",
                dto.getBrand(), dto.getTitle(), dto.getExpiryDate());
    }

    private void validateDateFormat(String dateString) {
        try {
            LocalDate.parse(dateString);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "날짜 형식이 올바르지 않습니다 (YYYY-MM-DD 형식 필요): " + dateString, e);
        }
    }

    private OcrRequestDto buildRequest(String base64Image) {
        if (base64Image == null || base64Image.trim().isEmpty()) {
            throw new IllegalArgumentException("Base64 인코딩된 이미지가 필요합니다");
        }

        String systemPrompt = buildSystemPrompt();
        List<OcrRequestDto.Content> userContent = buildUserContent(base64Image);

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
                .type(RESPONSE_FORMAT_JSON)
                .build();

        return OcrRequestDto.builder()
                .model(OPENAI_API_MODEL)
                .messages(List.of(systemMessage, userMessage))
                .responseFormat(responseFormat)
                .build();
    }

    private List<OcrRequestDto.Content> buildUserContent(String base64Image) {
        OcrRequestDto.Content textContent = OcrRequestDto.Content.builder()
                .type(CONTENT_TYPE_TEXT)
                .text(DEFAULT_ANALYSIS_MESSAGE)
                .build();

        OcrRequestDto.ImageUrl image = OcrRequestDto.ImageUrl.builder()
                .url(base64Image)
                .build();

        OcrRequestDto.Content imageContent = OcrRequestDto.Content.builder()
                .type(CONTENT_TYPE_IMAGE)
                .imageUrl(image)
                .build();

        return List.of(textContent, imageContent);
    }

    private String buildSystemPrompt() {
        StringBuilder prompt = new StringBuilder();

        prompt.append("너는 제공된 기프티콘 이미지 정보를 분석하여 JSON 객체를 생성하는 전문가야. ");
        prompt.append("응답은 오직 JSON으로만 해야 하며, 다른 어떠한 텍스트도 포함하면 안 돼.\n\n");

        // 브랜드 식별 가이드 추가
        prompt.append("브랜드 식별 가이드:\n");
        BRAND_IDENTIFIERS.forEach((brand, identifier) ->
                prompt.append("- ").append(brand).append(": ").append(identifier).append("\n"));

        prompt.append("\n브랜드별 정확한 title 매핑:\n");
        prompt.append(buildTitleMappings());

        prompt.append("\n허용된 브랜드: ").append(ALLOWED_BRANDS).append("\n");

        // 유효기간 처리 가이드 강화
        prompt.append("\n유효기간 처리 가이드:\n");
        prompt.append("1. 기간으로 표시된 경우 (예: '24.11.29 ~ 24.12.29', '2024.01.15 ~ 2024.02.15'):\n");
        prompt.append("   - 뒷부분 날짜(만료일)만 추출하여 YYYY-MM-DD 형식으로 변환\n");
        prompt.append("   - 예시: '24.12.29' → '2024-12-29', '2024.02.15' → '2024-02-15'\n");
        prompt.append("2. 만료일만 표시된 경우 (예: '2024.12.29', '24/12/29'):\n");
        prompt.append("   - 해당 날짜를 YYYY-MM-DD 형식으로 변환\n");
        prompt.append("3. 년도가 2자리인 경우 20을 앞에 붙여서 4자리로 변환 (예: 24 → 2024)\n");
        prompt.append("4. 날짜 구분자는 모두 '-'로 통일\n");
        prompt.append("5. 유효기간 관련 키워드: '유효기간', '만료일', '사용기한', '기간' 등\n\n");

        prompt.append("응답 형식:\n");
        prompt.append("{\n");
        prompt.append("  \"title\": \"정확한 상품명\",\n");
        prompt.append("  \"brand\": \"브랜드명\",\n");
        prompt.append("  \"expiryDate\": \"YYYY-MM-DD\"\n");
        prompt.append("}\n\n");

        prompt.append("중요: expiryDate는 반드시 포함되어야 하며, null이거나 빈 값이면 안 됩니다.");

        return prompt.toString();
    }

    private String buildTitleMappings() {
        return """
                1. 스타벅스 기프티콘:
                   - 달콤한 가나슈 관련 → {"title": "[스타벅스] 스타벅스 달콤한 가나슈 세트", "brand": "스타벅스"}
                   - 시원하게 함께 관련 → {"title": "[스타벅스]시원하게함께(ICE)", "brand": "스타벅스"}
                
                2. 투썸플레이스 기프티콘:
                   - 아메리카노 관련 → {"title": "아이스 카페 아메리카노 T", "brand": "투썸플레이스"}
                   - 초콜릿 관련 → {"title": "아이스 시그니처 초콜릿 T", "brand": "투썸플레이스"}
                
                3. 메가MGC커피 기프티콘:
                   - 아이스 아메리카노 → {"title": "[메가MGC커피] (ICE)아메리카노", "brand": "메가MGC커피"}
                   - 핫 아메리카노 → {"title": "[메가MGC커피] (HOT)아메리카노", "brand": "메가MGC커피"}
                
                4. 파리바게트/파리크라상:
                   - 아메리카노 R → {"title": "아이스 아메리카노(R)", "brand": "파리바게트"}
                
                5. 배스킨라빈스:
                   - 더블레귤러 → {"title": "더블레귤러 아이스크림", "brand": "배스킨라빈스"}
                   - 싱글킹 → {"title": "싱글킹 아이스크림", "brand": "배스킨라빈스"}
                
                6. GS25:
                   - 5천원 상품권 → {"title": "[GS25] GS25 5천원", "brand": "GS25"}
                """;
    }
}