package com.ssafy.fintech.gifthub.menu.service;

import com.ssafy.fintech.gifthub.menu.dto.CreateMenuRequestDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface MenuService {
    PriceHistoryResponseDto getPriceHistory(Long userId, Long gifticonId);
    void createMenu(MultipartFile file, CreateMenuRequestDto requestDto);
    int recommendPrice(Long userId, Long gifticonId);
}