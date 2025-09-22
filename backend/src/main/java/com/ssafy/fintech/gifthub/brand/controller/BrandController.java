package com.ssafy.fintech.gifthub.brand.controller;

import com.ssafy.fintech.gifthub.brand.dto.BrandResponseDto;
import com.ssafy.fintech.gifthub.brand.dto.MyBrandResponseDto;
import com.ssafy.fintech.gifthub.brand.service.BrandService;
import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Brand", description = "브랜드 관리 API")
public class BrandController {

    private final BrandService brandService;

    @Operation(summary = "브랜드 목록 조회", description = "모든 브랜드 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<BrandResponseDto>>> getBrands() {
        List<BrandResponseDto> brands = brandService.getBrands();
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "브랜드 목록 조회에 성공하였습니다.", brands));
    }

    @Operation(summary = "내 기프티콘 브랜드 목록 조회", description = "사용자가 보유한 기프티콘의 브랜드 목록을 조회합니다.")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<MyBrandResponseDto>>> getMyBrands(
            @Parameter(hidden = true) @UserId Long userId) {
        List<MyBrandResponseDto> myBrands = brandService.getMyBrands(userId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "내 기프티콘 브랜드 목록 조회에 성공하였습니다.", myBrands));
    }
}
