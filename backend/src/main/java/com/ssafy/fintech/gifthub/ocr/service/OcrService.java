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

    public Mono<GifticonOcrDto> extractGifticonInfo(MultipartFile file) {
        return Mono.fromCallable(() -> Base64Encoder.encode(file))
                .flatMap(encodedString -> {
                    OcrRequestDto requestDto = buildRequest(encodedString);

                    // **여기서 JSON 본문을 로그로 출력**
                    try {
                        String jsonPayload = objectMapper.writeValueAsString(requestDto);
                        System.out.println("Sending JSON Payload: " + jsonPayload);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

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
                .content("너는 제공된 기프티콘 이미지 정보를 분석하여 JSON 객체를 생성하는 전문가야. 응답은 오직 JSON으로만 해야 하며, 다른 어떠한 텍스트도 포함하면 안 돼. 응답은 title, expires_at, brand 세 가지 필드를 포함해야 해. {\"title\": \"기프티콘 이름\", \"expires_at\": \"YYYY-MM-DD\", \"brand\": \"사용처\"}")
                .build();

        // User Message
        OcrRequestDto.Message userMessage = OcrRequestDto.Message.builder()
                .role("user")
                .content(userContent)
                .build();

        OcrRequestDto.ResponseFormat responseFormat = OcrRequestDto.ResponseFormat.builder().type("json_object").build();

        return OcrRequestDto.builder()
                .model("gpt-5-nano")
                .messages(List.of(systemMessage, userMessage))
                .responseFormat(responseFormat)
                .build();
    }
}
