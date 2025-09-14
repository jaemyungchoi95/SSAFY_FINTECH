package com.ssafy.fintech.gifthub.s3.service;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface S3Service {
    String upload(@NotNull MultipartFile multipartFile, @NotNull String dirName) throws IOException;
}