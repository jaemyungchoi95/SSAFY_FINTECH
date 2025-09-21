package com.ssafy.fintech.gifthub.ai.service;

import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryDto;

import java.time.LocalDate;
import java.util.List;

public interface AiService {
    int recommendPrice(List<PriceHistoryDto> priceHistory, LocalDate expiresAt, int originalPrice);
}
