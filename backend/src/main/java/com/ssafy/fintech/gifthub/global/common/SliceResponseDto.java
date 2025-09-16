package com.ssafy.fintech.gifthub.global.common;

import java.util.List;

// 무한 스크롤용 responseDto
public record SliceResponseDto<T>(
        String cursor,
        List<T> items
) {
    public static <T> SliceResponseDto<T> of(String cursor, List<T> items) {
        return new SliceResponseDto<>(cursor, items);
    }
}
