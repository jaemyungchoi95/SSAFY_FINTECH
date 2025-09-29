package com.ssafy.fintech.gifthub.post.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.post.dto.request.CreatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.request.UpdatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostDetailResponseDto;
import com.ssafy.fintech.gifthub.post.dto.response.SimplePostResponseDto;
import com.ssafy.fintech.gifthub.post.service.PostService;
import com.ssafy.fintech.gifthub.tracking.event.PostClickEvent;
import org.springframework.context.ApplicationEventPublisher;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j(topic = "PostController")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Tag(name = "Post", description = "거래글 관리 API")
public class PostController {

    private final PostService postService;
    private final ApplicationEventPublisher eventPublisher;

    @Operation(
        summary = "거래글 등록",
        description = "기프티콘을 판매하기 위한 거래글을 등록합니다. 로그인된 사용자만 등록할 수 있습니다."
    )
    @PostMapping
    public ResponseEntity<ApiResponse<PostDetailResponseDto>> createPost(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "거래글 등록 요청 정보", required = true)
            @RequestBody CreatePostRequestDto requestDto) {
        return ResponseEntity.ok(
                ApiResponse.created(
                        postService.createPost(userId, requestDto)
                ));
    }

    @Operation(summary = "거래글 목록 조회", description = "전체 거래글 또는 특정 사용자의 거래글 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<SliceResponseDto<SimplePostResponseDto>>> getPosts(
            @Parameter(description = "특정 사용자 ID (선택사항)") @RequestParam(name = "userId", required = false) Long userId,
            @Parameter(description = "정렬 방식 (LATEST, PRICE_ASC, EXPIRY_ASC)") @RequestParam(name = "sortMode", defaultValue = "LATEST") CursorTokenUtil.SortMode sortMode,
            @Parameter(description = "페이징을 위한 커서 토큰") @RequestParam(name = "cursor", required = false) String cursorToken,
            @Parameter(description = "조회할 거래글 개수 (기본값: 10)") @RequestParam(name = "limit", defaultValue = "10") int limit) {
        SliceResponseDto<SimplePostResponseDto> slice = postService.getPosts(userId, sortMode, cursorToken, limit);
        return ResponseEntity.ok(ApiResponse.ok(slice));
    }

    @Operation(summary = "브랜드별 거래글 조회", description = "특정 브랜드의 거래글 목록을 조회합니다.")
    @GetMapping("/brand/{brandId}")
    public ResponseEntity<ApiResponse<SliceResponseDto<SimplePostResponseDto>>> getPostsByBrand(
            @Parameter(description = "브랜드 ID", required = true) @PathVariable Long brandId,
            @Parameter(description = "정렬 방식 (LATEST, PRICE_ASC, EXPIRY_ASC)") @RequestParam(name = "sortMode", defaultValue = "LATEST") CursorTokenUtil.SortMode sortMode,
            @Parameter(description = "페이징을 위한 커서 토큰") @RequestParam(name = "cursor", required = false) String cursor,
            @Parameter(description = "조회할 거래글 개수 (기본값: 10)") @RequestParam(name = "limit", defaultValue = "10") int limit) {
        SliceResponseDto<SimplePostResponseDto> slice = postService.getPostsByBrand(brandId, sortMode, cursor, limit);
        return ResponseEntity.ok(ApiResponse.ok(slice));
    }

    @Operation(summary = "거래글 상세 조회", description = "거래글의 상세 정보를 조회합니다.")
    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostDetailResponseDto>> getPostDetail(
            @Parameter(hidden = true) @UserId(required = false) Long userId,
            @Parameter(description = "거래글 ID", required = true) @PathVariable Long postId,
            @Parameter(description = "클릭 소스 (추천 등)") @RequestParam(name = "source", required = false, defaultValue = "direct") String source) {

        PostDetailResponseDto postDetail = postService.getPostDetail(userId, postId);

        // 클릭 이벤트 발행 (로그인된 사용자만)
        if (userId != null) {
            String sessionId = "session_" + userId + "_" + System.currentTimeMillis();

            PostClickEvent clickEvent = new PostClickEvent(
                    this,
                    sessionId,
                    userId,
                    postId,
                    source,
                    java.util.Map.of(
                            "timestamp", java.time.LocalDateTime.now().toString(),
                            "menuName", postDetail.menuName(),
                            "menuDescription", postDetail.menuDescription(),
                            "sellerName", postDetail.sellerName()
                    )
            );

            eventPublisher.publishEvent(clickEvent);
            log.debug("Published PostClickEvent for user: {}, post: {}, source: {}", userId, postId, source);
        }

        return ResponseEntity.ok(ApiResponse.ok(postDetail));
    }

    @Operation(summary = "거래글 수정", description = "거래글의 가격을 수정합니다.")
    @PutMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostDetailResponseDto>> updatePost(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "거래글 ID", required = true) @PathVariable Long postId,
            @Parameter(description = "거래글 수정 정보", required = true) @RequestBody UpdatePostRequestDto requestDto) {
        PostDetailResponseDto updatedPost = postService.updatePost(userId, postId, requestDto);
        return ResponseEntity.ok(ApiResponse.ok(updatedPost));
    }

    @Operation(summary = "거래글 삭제", description = "거래글을 삭제합니다.")
    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse<?>> deletePost(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "거래글 ID", required = true) @PathVariable Long postId) {
        postService.deletePost(userId, postId);
        return ResponseEntity.ok(ApiResponse.noContent());
    }
}
