package com.ssafy.fintech.gifthub.menu.service;

import com.ssafy.fintech.gifthub.brand.entity.Brand;
import com.ssafy.fintech.gifthub.brand.repository.BrandRepository;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.global.dto.PriceInfo;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.global.service.RedisService;
import com.ssafy.fintech.gifthub.menu.dto.CreateMenuRequestDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
import com.ssafy.fintech.gifthub.menu.dto.ai.ChatRequest;
import com.ssafy.fintech.gifthub.menu.dto.ai.ChatResponse;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.menu.entity.MenuAveragePrice;
import com.ssafy.fintech.gifthub.menu.repository.MenuAveragePriceRepository;
import com.ssafy.fintech.gifthub.menu.repository.MenuRepository;
import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuServiceImpl implements MenuService {

    private final RedisService redisService;
    private final MenuRepository menuRepository;
    private final BrandRepository brandRepository;
    private final S3Service s3Service;
    private final GifticonRepository gifticonRepository;
    private final MenuAveragePriceRepository menuAveragePriceRepository;
    private final WebClient webClient;
    private static final String OPENAI_API_MODEL = "gpt-5-nano";

    @Override
    public PriceHistoryResponseDto getPriceHistory(Long userId, Long gifticonId) {
        Gifticon gifticon = gifticonRepository.findById(gifticonId)
                .orElseThrow(() -> CustomException.of(ErrorCode.GIFTICON_NOT_FOUND));

        // 조회하는 기프티콘이 자신의 기프티콘이 아닌 경우
        if (!Objects.equals(gifticon.getUser().getId(), userId)) {
            throw CustomException.of(ErrorCode.GIFTICON_ACCESS_DENIED);
        }

        Menu menu = gifticon.getMenu();
        String brandName = menu.getBrand().getName();
        String menuName = menu.getName();

        int todayAveragePrice = getTodayAveragePrice(brandName, menuName);

        List<MenuAveragePrice> recentPrices = menuAveragePriceRepository.findRecent7ByMenuId(menu.getId());
        Collections.reverse(recentPrices); // 오래된 순으로 정렬
        List<PriceHistoryDto> history = recentPrices.stream()
                .map(price -> PriceHistoryDto.of(price.getDate(), price.getAveragePrice()))
                .collect(Collectors.toList());
        return PriceHistoryResponseDto.of(todayAveragePrice, history);
    }

    @Override
    @Transactional
    public void createMenu(MultipartFile file, CreateMenuRequestDto requestDto) {
        S3UploadDto s3UploadDto = s3Service.uploadWithKey(file, requestDto.getS3_key());

        Brand brand = brandRepository.findById(requestDto.getBrand_id())
            .orElseThrow(() -> CustomException.of(ErrorCode.BRAND_NOT_FOUND));

        Menu menu = Menu.builder()
            .name(requestDto.getName())
            .title(requestDto.getTitle())
            .description(requestDto.getDescription())
            .price(requestDto.getPrice())
            .brand(brand)
            .s3Image(S3Image.create(s3UploadDto.getBucket(), s3UploadDto.getS3Key()))
            .build();

        menuRepository.save(menu);
    }

    private int getTodayAveragePrice(String brandName, String menuName) {
        PriceInfo todayPriceInfo = redisService.getPriceInfo(brandName, menuName, LocalDate.now());
        int todayAveragePrice = 0;
        if (todayPriceInfo != null && todayPriceInfo.getTradeCount() > 0) {
            todayAveragePrice = todayPriceInfo.getTotalPrice() / todayPriceInfo.getTradeCount();
        }
        return todayAveragePrice;
    }

    @Override
    public int recommendPrice(Long userId, Long gifticonId) {
        Gifticon gifticon = gifticonRepository.findById(gifticonId)
                .orElseThrow(() -> CustomException.of(ErrorCode.GIFTICON_NOT_FOUND));

        if (!Objects.equals(gifticon.getUser().getId(), userId)) {
            throw CustomException.of(ErrorCode.GIFTICON_ACCESS_DENIED);
        }

        Menu menu = gifticon.getMenu();

        List<MenuAveragePrice> recentPrices = menuAveragePriceRepository.findRecent7ByMenuId(menu.getId());
        Collections.reverse(recentPrices);
        List<PriceHistoryDto> history = recentPrices.stream()
                .map(price -> PriceHistoryDto.of(price.getDate(), price.getAveragePrice()))
                .collect(Collectors.toList());

        return getRecommendPriceAI(history, gifticon.getExpiresAt(), gifticon.getMenu().getPrice());
    }

    private int getRecommendPriceAI(List<PriceHistoryDto> priceHistory, LocalDate expiresAt, int originalPrice) {
        String prompt = createPrompt(priceHistory, expiresAt, originalPrice);
        ChatRequest request = new ChatRequest(OPENAI_API_MODEL, prompt);
        ChatResponse response = webClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .block();
        return parsePrice(response.choices().get(0).message().content());
    }

    private String createPrompt(List<PriceHistoryDto> priceHistory, LocalDate expiresAt, int originalPrice) {
        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDate.now(), expiresAt);
        String historyString = priceHistory.stream()
                .map(h -> h.date() + ": " + h.averagePrice())
                .collect(Collectors.joining("\n"));
        StringBuilder prompt = new StringBuilder();
        prompt.append("기프티콘의 7일간의 평균 거래가, 남은 날짜, 정가를 기반으로 오늘의 적절한 판매가를 추측해서 알려줘");
        prompt.append("단순 평균가를 원하는게 아니라 흐름에 따라 적절한 가격을 산정하는 것이 중요한 것임을 명심해");
        prompt.append("거래가 정보가 5일보다 적으면 정가의 40~90% 사이를 남은 유효기간에 따라서 정하고 응답해");
        prompt.append("응답은 100으로 나눌 수 있는 정수이고, 숫자만 응답해");
        prompt.append("7일간의 평균 거래가 = ").append(historyString);
        prompt.append("남을 날짜 = ").append(daysUntilExpiration);
        prompt.append("정가 = ").append(originalPrice);
        return prompt.toString();
    }

    private int parsePrice(String response) {
        if (response == null || response.isBlank()) {
            throw CustomException.of(ErrorCode.PRICE_PARSE_ERROR);
        }
        return Integer.parseInt(response.replaceAll("[^0-9]", ""));
    }
}