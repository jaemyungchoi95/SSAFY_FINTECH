package com.ssafy.fintech.gifthub.s3.service;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.s3.dto.S3UploadDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service {

    private final AmazonS3Client amazonS3Client;
    private static final long EXPIRATION_SIZE = 1000 * 60 * 5; // 5분

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    @Value("${cloud.aws.s3.region")
    private String region;

    @Override
    @Transactional
    public S3UploadDto upload(MultipartFile multipartFile, String dirName) {
        String s3Key = dirName + "/" + UUID.randomUUID() + "-" + multipartFile.getOriginalFilename();

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(multipartFile.getSize());
        metadata.setContentType(multipartFile.getContentType());

        try {
            amazonS3Client.putObject(bucket, s3Key, multipartFile.getInputStream(), metadata);
        } catch (IOException e) {
            throw CustomException.of(ErrorCode.S3_UPLOAD_ERROR);
        }
        String fileUrl = amazonS3Client.getUrl(bucket, s3Key).toString();

        return S3UploadDto.builder()
            .bucket(bucket)
            .s3Key(s3Key)
            .fileUrl(fileUrl)
            .build();
    }

    @Override
    public String getPresignedUrl(String bucketName, String objectKey) {
        try {
            Date expiration = new Date();
            long expTimeMillis = expiration.getTime();
            expTimeMillis += EXPIRATION_SIZE;
            expiration.setTime(expTimeMillis);
            GeneratePresignedUrlRequest generatePresignedUrlRequest =
                    new GeneratePresignedUrlRequest(bucketName, objectKey)
                            .withMethod(HttpMethod.GET)
                            .withExpiration(expiration);
            URL url = amazonS3Client.generatePresignedUrl(generatePresignedUrlRequest);
            return url.toString();
        } catch (Exception e) {
            throw CustomException.of(ErrorCode.PRESIGNED_URL_GENERATION_ERROR);
        }
    }

    @Override
    public void deleteFile(String objectKey) {
        amazonS3Client.deleteObject(bucket, objectKey);
    }

    @Override
    @Transactional
    public S3UploadDto uploadWithKey(MultipartFile multipartFile, String s3Key) {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(multipartFile.getSize());
        metadata.setContentType(multipartFile.getContentType());

        try {
            amazonS3Client.putObject(bucket, s3Key, multipartFile.getInputStream(), metadata);
        } catch (IOException e) {
            throw CustomException.of(ErrorCode.S3_UPLOAD_ERROR);
        }
        String fileUrl = amazonS3Client.getUrl(bucket, s3Key).toString();

        return S3UploadDto.builder()
            .bucket(bucket)
            .s3Key(s3Key)
            .fileUrl(fileUrl)
            .build();
    }

}