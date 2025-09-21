package com.ssafy.fintech.gifthub.menu.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.menu.dto.CreateMenuRequestDto;
import com.ssafy.fintech.gifthub.menu.dto.PriceHistoryResponseDto;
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

    @GetMapping("/price-history")
    public ResponseEntity<ApiResponse<PriceHistoryResponseDto>> getPriceHistory(
            @UserId Long userId,
            @RequestParam Long gifticonId
    ) {
        PriceHistoryResponseDto priceHistory = menuService.getPriceHistory(userId, gifticonId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "가격 기록 조회 성공", priceHistory));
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
}