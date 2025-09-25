package com.ssafy.fintech.gifthub.search.controller;

import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.post.dto.response.SimplePostResponseDto;
import com.ssafy.fintech.gifthub.post.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j(topic = "SearchController")
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "게시글 검색 API")
public class SearchController {

    private final PostService postService;

    @Operation(summary = "게시글 검색", description = "브랜드명 또는 상품명으로 게시글을 검색합니다. 유효기간순으로 정렬됩니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<SliceResponseDto<SimplePostResponseDto>>> searchPosts(
            @Parameter(description = "검색 키워드", required = true) @RequestParam(name = "q") String query,
            @Parameter(description = "페이징을 위한 커서 토큰") @RequestParam(required = false) String cursor,
            @Parameter(description = "조회할 게시글 개수 (기본값: 10)") @RequestParam(defaultValue = "10") int limit) {

        SliceResponseDto<SimplePostResponseDto> slice = postService.searchPosts(query, cursor, limit);
        return ResponseEntity.ok(ApiResponse.ok(slice));
    }
}