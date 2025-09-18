package com.ssafy.fintech.gifthub.s3.service;

import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import org.springframework.web.multipart.MultipartFile;

public interface S3Service {
    S3UploadDto upload(MultipartFile multipartFile, String dirName);
    String getPresignedUrl(String bucketName, String objectKey);
    void deleteFile(String objectKey);
}