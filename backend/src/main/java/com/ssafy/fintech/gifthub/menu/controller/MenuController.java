package com.ssafy.fintech.gifthub.menu.controller;

import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.menu.dto.CreateMenuRequestDto;
import com.ssafy.fintech.gifthub.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menus")
public class MenuController {

    private final MenuService menuService;

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createMenu(
        @RequestPart("file") MultipartFile file,
        @ModelAttribute CreateMenuRequestDto requestDto
    ) {
        menuService.createMenu(file, requestDto);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "메뉴를 성공적으로 등록했습니다.", null));
    }
}