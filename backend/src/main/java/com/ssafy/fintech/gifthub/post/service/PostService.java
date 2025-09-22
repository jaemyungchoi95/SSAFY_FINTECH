package com.ssafy.fintech.gifthub.post.service;

import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.post.dto.request.CreatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.request.UpdatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostDetailResponseDto;
import com.ssafy.fintech.gifthub.post.dto.response.SimplePostResponseDto;
import org.springframework.transaction.annotation.Transactional;

public interface PostService {
    @Transactional
    PostDetailResponseDto createPost(Long userId, CreatePostRequestDto requestDto);

    SliceResponseDto<SimplePostResponseDto> getPosts(Long userId, CursorTokenUtil.SortMode sortMode, String cursor, int limit);

    SliceResponseDto<SimplePostResponseDto> getPostsByBrand(Long brandId, CursorTokenUtil.SortMode sortMode, String cursor, int limit);

    PostDetailResponseDto getPostDetail(Long userId, Long postId);

    @Transactional
    PostDetailResponseDto updatePost(Long userId, Long postId, UpdatePostRequestDto requestDto);

    @Transactional
    void deletePost(Long userId, Long postId);

    SliceResponseDto<SimplePostResponseDto> searchPosts(String keyword, String cursor, int limit);
}
