package com.ssafy.fintech.gifthub.post.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public record PostResponseDto(
        Long id,
        String menu,
        String brand,
        String image_url,
        int regular_price,
        int discount_price,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate expires_at
) {}
