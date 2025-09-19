package com.ssafy.fintech.gifthub.global.common;

import org.springframework.data.domain.Slice;

import java.util.List;

// 무한 스크롤용 responseDto
public record SliceResponseDto<T>(
        String cursor,
        List<T> items
) {
    public static <T> SliceResponseDto<T> of(String cursor, List<T> items) {
        return new SliceResponseDto<>(cursor, items);
    }

    public static <T> SliceResponseDto<T> of(Slice<T> slice) {
        String cursor = null;
        if (slice.hasNext()) {
            cursor = String.valueOf(slice.getNumber() + 1);
        }
        return new SliceResponseDto<>(cursor, slice.getContent());
    }
}
