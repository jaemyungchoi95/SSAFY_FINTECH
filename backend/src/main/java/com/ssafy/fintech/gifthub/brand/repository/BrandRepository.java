package com.ssafy.fintech.gifthub.brand.repository;

import com.ssafy.fintech.gifthub.brand.dto.BrandMenuQueryDto;
import com.ssafy.fintech.gifthub.brand.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
    Optional<Brand> findByName(String name);

    @Query("SELECT DISTINCT g.menu.brand FROM Gifticon g WHERE g.user.id = :userId")
    List<Brand> findBrandsByUserId(@Param("userId") Long userId);

    @Query("SELECT NEW com.ssafy.fintech.gifthub.brand.dto.BrandMenuQueryDto(b.id, b.name, m.id, m.title) " +
            "FROM Brand b JOIN b.menus m")
    List<BrandMenuQueryDto> findBrandMenuDetails();
}
