package com.ssafy.fintech.gifthub.menu.service;

import com.ssafy.fintech.gifthub.menu.dto.CreateMenuRequestDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public interface MenuService {
    PriceHistoryResponseDto getPriceHistory(Long userId, Long gifticonId);
    void createMenu(MultipartFile file, CreateMenuRequestDto requestDto);
    int recommendPrice(List<PriceHistoryDto> priceHistory, LocalDate expiresAt, int originalPrice);
}