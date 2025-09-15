package com.ssafy.fintech.gifthub.s3.service;

import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public interface S3Service {
    S3UploadDto upload(@NotNull MultipartFile multipartFile, @NotNull String dirName);
    String getPresignedUrl(@NotNull String bucketName, @NotNull String objectKey);
}