package com.ssafy.fintech.gifthub.menu.repository;

import com.ssafy.fintech.gifthub.menu.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    @Query("SELECT m FROM Menu m JOIN m.brand b WHERE m.title = :menuTitle AND b.name = :brandName")
    Optional<Menu> findFirstByMenuNameAndBrandName(@Param("menuTitle") String menuName, @Param("brandName") String brandName);
}