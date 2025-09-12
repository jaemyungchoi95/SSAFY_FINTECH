package com.ssafy.fintech.gifthub.brand.service;

import com.ssafy.fintech.gifthub.brand.dto.BrandResponseDto;
import com.ssafy.fintech.gifthub.brand.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    public List<BrandResponseDto> getBrands() {
        return brandRepository.findAll().stream()
                .map(brand -> BrandResponseDto.builder()
                        .id(brand.getId())
                        .name(brand.getName())
                        .logoUrl(brand.getLogoUrl())
                        .build())
                .collect(Collectors.toList());
    }
}
