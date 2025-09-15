package com.ssafy.fintech.gifthub.s3.service;

import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service {

    private final AmazonS3Client amazonS3Client;

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    @Override
    public S3UploadDto upload(@NotNull MultipartFile multipartFile, @NotNull String dirName) throws IOException {
        String s3Key = dirName + "/" + UUID.randomUUID() + "-" + multipartFile.getOriginalFilename();

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(multipartFile.getSize());
        metadata.setContentType(multipartFile.getContentType());

        amazonS3Client.putObject(bucket, s3Key, multipartFile.getInputStream(), metadata);
        String fileUrl = amazonS3Client.getUrl(bucket, s3Key).toString();

        return S3UploadDto.builder()
            .bucket(bucket)
            .s3Key(s3Key)
            .fileUrl(fileUrl)
            .build();
    }
}