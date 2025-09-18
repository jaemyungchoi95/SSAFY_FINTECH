package com.ssafy.fintech.gifthub.menu.service;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.global.dto.PriceInfo;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.global.service.RedisService;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.menu.entity.MenuAveragePrice;
import com.ssafy.fintech.gifthub.menu.repository.MenuAveragePriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuServiceImpl implements MenuService {

    private final RedisService redisService;
    private final GifticonRepository gifticonRepository;
    private final MenuAveragePriceRepository menuAveragePriceRepository;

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
                .map(price -> PriceHistoryDto.of(price.getDate(), price.getAverage_price()))
                .collect(Collectors.toList());

        // TODO: AI 추천 가격 결정 필요
        int aiRecommendPrice = 0;
        return PriceHistoryResponseDto.of(todayAveragePrice, aiRecommendPrice, history);
    }

    private int getTodayAveragePrice(String brandName, String menuName) {
        PriceInfo todayPriceInfo = redisService.getPriceInfo(brandName, menuName, LocalDate.now());
        int todayAveragePrice = 0;
        if (todayPriceInfo != null && todayPriceInfo.getTradeCount() > 0) {
            todayAveragePrice = todayPriceInfo.getTotalPrice() / todayPriceInfo.getTradeCount();
        }
        return todayAveragePrice;
    }
}