package com.ssafy.fintech.gifthub.brand.repository;

import com.ssafy.fintech.gifthub.brand.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
}
