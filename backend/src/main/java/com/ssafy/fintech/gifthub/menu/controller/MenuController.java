package com.ssafy.fintech.gifthub.menu.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
import com.ssafy.fintech.gifthub.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menus")
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/price-history")
    public ResponseEntity<ApiResponse<PriceHistoryResponseDto>> getPriceHistory(
            @UserId Long userId,
            @RequestParam Long gifticonId
    ) {
        PriceHistoryResponseDto priceHistory = menuService.getPriceHistory(userId, gifticonId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "가격 기록 조회 성공", priceHistory));
    }
}
