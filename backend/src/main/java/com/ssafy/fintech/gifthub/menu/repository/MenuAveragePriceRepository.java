package com.ssafy.fintech.gifthub.menu.repository;

import com.ssafy.fintech.gifthub.menu.entity.MenuAveragePrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MenuAveragePriceRepository extends JpaRepository<MenuAveragePrice, Long> {
    @Query("SELECT m FROM MenuAveragePrice m WHERE m.menu.id = :menuId ORDER BY m.date DESC LIMIT 7")
    List<MenuAveragePrice> findRecent7ByMenuId(@Param("menuId") Long menuId);
}
