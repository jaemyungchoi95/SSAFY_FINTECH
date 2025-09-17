package com.ssafy.fintech.gifthub.post.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.post.dto.request.CreatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.request.UpdatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostDetailResponseDto;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.post.dto.response.SimplePostResponseDto;
import com.ssafy.fintech.gifthub.post.service.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j(topic = "PostController")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 거래글 등록
    @PostMapping
    public ResponseEntity<ApiResponse<PostDetailResponseDto>> createPost(@UserId Long userId,
                                                                         @RequestBody CreatePostRequestDto requestDto) {
        return ResponseEntity.ok(
                ApiResponse.created(
                        postService.createPost(userId, requestDto)
                ));
    }

    // 거래소 메인 목록 or 사용자별 거래글 목록 조회
    @GetMapping
    public ResponseEntity<ApiResponse<SliceResponseDto<SimplePostResponseDto>>> getPosts(
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "sortMode", defaultValue = "LATEST") CursorTokenUtil.SortMode sortMode,
            @RequestParam(name = "cursor", required = false) String cursorToken,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        SliceResponseDto<SimplePostResponseDto> slice = postService.getPosts(userId, sortMode, cursorToken, limit);
        return ResponseEntity.ok(ApiResponse.ok(slice));
    }

    // 브랜드별 거래글 목록 조회 (정렬 옵션 포함)
    @GetMapping("/brand/{brandId}")
    public ResponseEntity<ApiResponse<SliceResponseDto<SimplePostResponseDto>>> getPostsByBrand(
            @PathVariable Long brandId,
            @RequestParam(name = "sortMode", defaultValue = "LATEST") CursorTokenUtil.SortMode sortMode,
            @RequestParam(name = "cursor", required = false) String cursor,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        SliceResponseDto<SimplePostResponseDto> slice = postService.getPostsByBrand(brandId, sortMode, cursor, limit);
        return ResponseEntity.ok(ApiResponse.ok(slice));
    }

    // 단일 거래글 조회 (상세 페이지)
    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostDetailResponseDto>> getPostDetail(@UserId Long userId,
                                                                            @PathVariable Long postId) {
        PostDetailResponseDto postDetail = postService.getPostDetail(userId, postId);
        return ResponseEntity.ok(ApiResponse.ok(postDetail));
    }

    // 거래글 수정
    @PutMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostDetailResponseDto>> updatePost(@UserId Long userId,
                                                                                                              @PathVariable Long postId,
                                                                                                              @RequestBody UpdatePostRequestDto requestDto) {
        PostDetailResponseDto updatedPost = postService.updatePost(userId, postId, requestDto);
        return ResponseEntity.ok(ApiResponse.ok(updatedPost));
    }

    // 거래글 삭제
    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse<?>> deletePost(@UserId Long userId, @PathVariable Long postId) {
        postService.deletePost(userId, postId);
        return ResponseEntity.ok(ApiResponse.noContent());
    }
}
