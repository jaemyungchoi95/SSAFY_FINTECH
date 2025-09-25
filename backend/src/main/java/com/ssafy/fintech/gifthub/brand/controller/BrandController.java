package com.ssafy.fintech.gifthub.brand.controller;

import com.ssafy.fintech.gifthub.brand.dto.MyBrandResponseDto;
import com.ssafy.fintech.gifthub.brand.dto.BrandResponseDto;
import com.ssafy.fintech.gifthub.brand.service.BrandService;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.annotation.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/brands")
public class BrandController {

    private final BrandService brandService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BrandResponseDto>>> getBrands() {
        List<BrandResponseDto> brands = brandService.getBrands();
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "브랜드 목록 조회에 성공하였습니다.", brands));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<MyBrandResponseDto>>> getMyBrands(@UserId Long userId) {
        List<MyBrandResponseDto> myBrands = brandService.getMyBrands(userId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "내 기프티콘 브랜드 목록 조회에 성공하였습니다.", myBrands));
    }
}
