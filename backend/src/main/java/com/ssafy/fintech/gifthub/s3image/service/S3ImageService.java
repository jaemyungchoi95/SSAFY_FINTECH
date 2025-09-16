package com.ssafy.fintech.gifthub.s3image.service;

import com.ssafy.fintech.gifthub.s3image.entity.S3Image;

public interface S3ImageService {
    S3Image save(S3Image s3Image);
}
