package com.ssafy.fintech.gifthub.menu.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.menu.dto.CreateMenuRequestDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
import com.ssafy.fintech.gifthub.menu.dto.RecommendPriceResponseDto;
import com.ssafy.fintech.gifthub.menu.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menus")
@Tag(name = "Menu", description = "메뉴 관리 API")
public class MenuController {

    private final MenuService menuService;

    @Operation(summary = "메뉴 가격 조회", description = "당일 거래 평균가, 지난 7일 평균 거래가를 조회합니다.")
    @GetMapping("/price-history")
    public ResponseEntity<ApiResponse<PriceHistoryResponseDto>> getPriceHistory(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "기프티콘 아이디", required = true)
            @RequestParam Long gifticonId
    ) {
        PriceHistoryResponseDto priceHistory = menuService.getPriceHistory(userId, gifticonId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "당일 거래 평균가, 지난 7일 평균 거래가 조회 완료", priceHistory));
    }

    @Operation(summary = "메뉴 등록 (개발자용)", description = "브랜드의 새로운 메뉴를 이미지와 함께 등록합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<?>> createMenu(
        @Parameter(description = "메뉴 이미지 파일", required = true)
        @RequestPart("file") MultipartFile file,
        @Parameter(description = "메뉴 등록 정보", required = true)
        @ModelAttribute CreateMenuRequestDto requestDto
    ) {
        menuService.createMenu(file, requestDto);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "메뉴를 성공적으로 등록했습니다.", null));
    }

    @Operation(summary = "(AI)메뉴 적정 판매가 추천", description = "메뉴의 적정 판매가를 추천합니다.")
    @GetMapping("/recommend-price")
    public ResponseEntity<ApiResponse<RecommendPriceResponseDto>> recommendPrice(
        @Parameter(hidden = true) @UserId Long userId,
        @Parameter(description = "기프티콘 아이디", required = true)
        @RequestParam Long gifticonId
    ) {
        int recommendPrice = menuService.recommendPrice(userId, gifticonId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "적정 판매가 추천이 완료되었습니다.", RecommendPriceResponseDto.of(recommendPrice)));
    }
}