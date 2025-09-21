package com.ssafy.fintech.gifthub.ai.service;

import com.ssafy.fintech.gifthub.ai.dto.ChatRequest;
import com.ssafy.fintech.gifthub.ai.dto.ChatResponse;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final WebClient webClient;

    @Override
    public int recommendPrice(List<PriceHistoryDto> priceHistory, LocalDate expiresAt, int originalPrice) {
        try {
            String prompt = createPrompt(priceHistory, expiresAt, originalPrice);

            ChatRequest request = new ChatRequest("gpt-3.5-turbo", prompt);

            ChatResponse response = webClient.post()
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ChatResponse.class)
                    .block();

            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                return originalPrice;
            }

            return parsePrice(response.getChoices().get(0).getMessage().getContent(), originalPrice);
        } catch (Exception e) {
            return originalPrice;
        }
    }

    private String createPrompt(List<PriceHistoryDto> priceHistory, LocalDate expiresAt, int originalPrice) {
        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDate.now(), expiresAt);
        String historyString = priceHistory.stream()
                .map(h -> h.getDate() + ": " + h.getPrice())
                .collect(Collectors.joining("\n"));

        return String.format(
                "정가 %d원, 만료일 %d일 남은 기프티콘의 추천 판매가는? 숫자만 알려줘. 거래 내역:\n%s",
                originalPrice, daysUntilExpiration, historyString
        );
    }

    private int parsePrice(String response, int originalPrice) {
        try {
            if (response == null || response.isBlank()) {
                return originalPrice;
            }
            int price = Integer.parseInt(response.replaceAll("[^0-9]", ""));
            return price == 0 ? originalPrice : price;
        } catch (NumberFormatException e) {
            return originalPrice;
        }
    }
}
