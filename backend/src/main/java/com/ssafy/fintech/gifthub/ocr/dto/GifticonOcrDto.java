package com.ssafy.fintech.gifthub.ocr.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
public class GifticonOcrDto {
    private String title;
    @JsonProperty("expires_at")
    private String expiresAt;
    private String brand;
}
