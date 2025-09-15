package com.ssafy.fintech.gifthub.brand.controller;

import com.ssafy.fintech.gifthub.brand.dto.BrandResponseDto;
import com.ssafy.fintech.gifthub.brand.service.BrandService;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    public ApiResponse<List<BrandResponseDto>> getBrands() {
        List<BrandResponseDto> brands = brandService.getBrands();
        return ApiResponse.of(HttpStatus.OK, "브랜드 목록 조회에 성공하였습니다.", brands);
    }
}
