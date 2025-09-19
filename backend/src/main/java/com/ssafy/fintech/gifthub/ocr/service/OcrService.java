package com.ssafy.fintech.gifthub.ocr.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.gifthub.global.util.Base64Encoder;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.ocr.dto.OcrRequestDto;
import com.ssafy.fintech.gifthub.ocr.dto.OcrResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OcrService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private static final String openaiApiModel = "gpt-5-nano";

    public Mono<GifticonOcrDto> extractGifticonInfo(MultipartFile file) {
        return Mono.fromCallable(() -> Base64Encoder.encode(file))
                .flatMap(encodedString -> {
                    OcrRequestDto requestDto = buildRequest(encodedString);
                    return webClient.post()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(requestDto)
                            .retrieve()
                            .bodyToMono(OcrResponseDto.class);
                })
                .flatMap(response -> {
                    try {
                        String content = response.getChoices().get(0).getMessage().getContent();
                        GifticonOcrDto gifticonOcrDto = objectMapper.readValue(content, GifticonOcrDto.class);
                        return Mono.just(gifticonOcrDto);
                    } catch (Exception e) {
                        return Mono.error(new RuntimeException("Failed to parse OCR response", e));
                    }
                })
                .onErrorMap(IOException.class, e -> new RuntimeException("Failed to encode file", e));
    }

    private OcrRequestDto buildRequest(String imageUrl) {
        String systemPrompt = "너는 제공된 기프티콘 이미지 정보를 분석하여 JSON 객체를 생성하는 전문가야. 응답은 오직 JSON으로만 해야 하며, 다른 어떠한 텍스트도 포함하면 안 돼.\n\n" +
                "브랜드별 Few-Shot 예시:\n" +
                "1. 스타벅스:\n" +
                "   - 아메리카노 기프티콘 → {\"title\": \"아메리카노\", \"expires_at\": \"2024-12-31\", \"brand\": \"스타벅스\"}\n" +
                "   - 아메리카노 R 기프티콘 → {\"title\": \"아메리카노 R\", \"expires_at\": \"2024-12-31\", \"brand\": \"스타벅스\"}\n" +
                "   - 시원하게 함께 기프티콘 → {\"title\": \"시원하게 함께\", \"expires_at\": \"2024-12-31\", \"brand\": \"스타벅스\"}\n\n" +
                "2. 투썸플레이스:\n" +
                "   - 달콤한 가나슈 세트 기프티콘 → {\"title\": \"달콤한 가나슈 세트\", \"expires_at\": \"2024-10-15\", \"brand\": \"투썸플레이스\"}\n" +
                "   - 아이스 시그니처 초콜릿 기프티콘 → {\"title\": \"아이스 시그니처 초콜릿\", \"expires_at\": \"2024-10-15\", \"brand\": \"투썸플레이스\"}\n\n" +
                "3. 메가MGC커피:\n" +
                "   - 아메리카노 기프티콘 → {\"title\": \"아메리카노\", \"expires_at\": \"2024-11-30\", \"brand\": \"메가MGC커피\"}\n\n" +
                "4. 파리바게트 / 파리크라상:\n" +
                "   - 아메리카노 기프티콘 → {\"title\": \"아메리카노\", \"expires_at\": \"2024-11-30\", \"brand\": \"파리바게트\"}\n\n" +
                "5. 배스킨라빈스:\n" +
                "   - 더블레귤러 아이스크림 기프티콘 → {\"title\": \"더블레귤러 아이스크림\", \"expires_at\": \"2024-11-30\", \"brand\": \"배스킨라빈스\"}\n" +
                "   - 싱글킹 아이스크림 기프티콘 → {\"title\": \"싱글킹 아이스크림\", \"expires_at\": \"2024-11-30\", \"brand\": \"배스킨라빈스\"}\n\n" +
                "6. CU/GS25/배달의민족 APP:\n" +
                "   - 모바일 상품권 5천원권 → {\"title\": \"모바일 상품권 5천원권\", \"expires_at\": \"2024-12-31\", \"brand\": \"CU\"}\n\n" +
                "허용된 브랜드: [\"스타벅스\", \"투썸플레이스\", \"배달의민족 APP\", \"CU\", \"메가MGC커피\", \"파리바게트\", \"GS25\", \"배스킨라빈스\"]\n" +
                "허용된 title: [\"달콤한 가나슈 세트\", \"시원하게 함께\", \"아메리카노\", \"아이스 시그니처 초콜릿\", \"아메리카노 R\", \"더블레귤러 아이스크림\", \"싱글킹 아이스크림\", \"모바일 상품권 5천원권\"]\n" +
                "유효기간은 이미지에서 읽어서 YYYY-MM-DD 형식으로 변환하세요.";

        // User Message Content
        OcrRequestDto.Content textContent = OcrRequestDto.Content.builder()
                .type("text")
                .text("이 이미지를 분석하고 기프티콘 정보를 JSON으로 알려줘.")
                .build();

        OcrRequestDto.ImageUrl image = OcrRequestDto.ImageUrl.builder().url(imageUrl).build();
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

        OcrRequestDto.ResponseFormat responseFormat = OcrRequestDto.ResponseFormat.builder().type("json_object").build();

        return OcrRequestDto.builder()
                .model(openaiApiModel)
                .messages(List.of(systemMessage, userMessage))
                .responseFormat(responseFormat)
                .build();
    }
}
