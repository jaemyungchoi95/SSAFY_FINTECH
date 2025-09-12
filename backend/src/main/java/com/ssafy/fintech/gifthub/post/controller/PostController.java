package com.ssafy.fintech.gifthub.post.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.api.ApiResponse;
import com.ssafy.fintech.gifthub.post.dto.request.CreatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostDetailResponseDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostSliceResponseDto;
import com.ssafy.fintech.gifthub.post.service.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j(topic = "PostController")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<ApiResponse<PostDetailResponseDto>> createPost(@UserId Long userId,
                                                                         @RequestBody CreatePostRequestDto requestDto) {
        return ResponseEntity.ok(
                ApiResponse.created(
                        postService.createPost(userId, requestDto)
                ));
    }

    // 거래소 메인에서 브랜드 아래 불러와지는 목록. 생성기준 최신순 무한 스크롤
    @GetMapping
    public ResponseEntity<ApiResponse<PostSliceResponseDto>> getPosts(
            @RequestParam(name = "cursor", required = false) String cursorToken,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        PostSliceResponseDto slice = postService.getPosts(cursorToken, limit);
        return ResponseEntity.ok(ApiResponse.ok(slice));
    }

    @GetMapping("/{brand_id}")
    public ResponseEntity<ApiResponse<List<>>
}
