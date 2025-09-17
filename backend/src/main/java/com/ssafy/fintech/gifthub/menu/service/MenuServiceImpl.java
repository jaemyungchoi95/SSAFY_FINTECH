package com.ssafy.fintech.gifthub.menu.service;

import com.ssafy.fintech.gifthub.global.dto.PriceInfo;
import com.ssafy.fintech.gifthub.global.service.RedisService;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.menu.repository.MenuAveragePriceRepository;
import com.ssafy.fintech.gifthub.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final RedisService redisService;
    private final MenuRepository menuRepository;
    private final MenuAveragePriceRepository menuAveragePriceRepository;

    @Override
    public PriceHistoryResponseDto getPriceHistory(String brand, String menuName) {
        PriceInfo todayPriceInfo = redisService.getPriceInfo(brand, menuName, LocalDate.now());
        int todayAveragePrice = 0;
        if (todayPriceInfo != null && todayPriceInfo.getTradeCount() > 0) {
            todayAveragePrice = todayPriceInfo.getTotalPrice() / todayPriceInfo.getTradeCount();
        }

        Menu menu = menuRepository.findFirstByMenuNameAndBrandName(menuName, brand)
            .orElse(null);

        List<PriceHistoryDto> history = Collections.emptyList();
        if (menu != null) {
            history = menuAveragePriceRepository.findPriceHistory(menu.getId()).stream()
                .map(price -> PriceHistoryDto.of(price.getDate(), price.getAverage_price()))
                .collect(Collectors.toList());
        }

        // ai_recommend_price is a placeholder
        return PriceHistoryResponseDto.of(todayAveragePrice, 0, history);
    }
}
