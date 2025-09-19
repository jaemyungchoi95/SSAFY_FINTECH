package com.ssafy.fintech.gifthub.menu.service;

import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;

public interface MenuService {
    PriceHistoryResponseDto getPriceHistory(Long userId, Long gifticonId);
}
