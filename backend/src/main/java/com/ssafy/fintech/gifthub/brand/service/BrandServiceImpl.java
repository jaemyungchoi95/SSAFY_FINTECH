package com.ssafy.fintech.gifthub.brand.service;

import com.ssafy.fintech.gifthub.brand.dto.BrandResponseDto;
import com.ssafy.fintech.gifthub.brand.dto.MyBrandResponseDto;
import com.ssafy.fintech.gifthub.brand.repository.BrandRepository;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final S3Service s3Service;

    @Override
    public List<BrandResponseDto> getBrands() {
        return brandRepository.findAll().stream()
                .map(brand -> {
                    String presignedUrl = null;
                    if (brand.getS3Image() != null) {
                        presignedUrl = s3Service.getPresignedUrl(brand.getS3Image().getBucket(), brand.getS3Image().getS3Key());
                    }
                    return BrandResponseDto.create(brand.getId(), brand.getName(), presignedUrl);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<MyBrandResponseDto> getMyBrands(Long userId) {
        return brandRepository.findBrandsByUserId(userId).stream()
                .map(brand -> MyBrandResponseDto.of(brand.getId(), brand.getName()))
                .collect(Collectors.toList());
    }
}
