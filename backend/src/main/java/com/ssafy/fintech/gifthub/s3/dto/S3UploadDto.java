package com.ssafy.fintech.gifthub.s3.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class S3UploadDto {
    private String bucket;
    private String s3Key;
    private String fileUrl;
}
