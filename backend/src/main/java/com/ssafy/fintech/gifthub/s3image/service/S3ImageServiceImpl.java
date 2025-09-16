package com.ssafy.fintech.gifthub.s3image.service;

import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.s3image.repository.S3ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class S3ImageServiceImpl implements S3ImageService {

    private final S3ImageRepository s3ImageRepository;

    @Override
    public S3Image save(S3Image s3Image) {
        return s3ImageRepository.save(s3Image);
    }
}
