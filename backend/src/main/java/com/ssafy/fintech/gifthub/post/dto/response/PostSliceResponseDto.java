package com.ssafy.fintech.gifthub.post.dto.response;

import java.util.List;

// 무한 스크롤용 responseDto
public record PostSliceResponseDto<T>(
        String cursor,
        List<T> items
) {
    public static <T> PostSliceResponseDto<T> of(String cursor, List<T> items) {
        return new PostSliceResponseDto<>(cursor, items);
    }
}
