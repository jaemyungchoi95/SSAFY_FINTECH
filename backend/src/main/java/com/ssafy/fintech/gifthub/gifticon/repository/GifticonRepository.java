package com.ssafy.fintech.gifthub.gifticon.repository;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GifticonRepository extends JpaRepository<Gifticon, Long> {
}
