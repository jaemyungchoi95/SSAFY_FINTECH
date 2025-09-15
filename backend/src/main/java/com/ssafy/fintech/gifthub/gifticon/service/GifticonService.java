package com.ssafy.fintech.gifthub.gifticon.service;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.menu.repository.MenuRepository;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GifticonService {

    private final GifticonRepository gifticonRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;

    public Gifticon saveGifticon(GifticonOcrDto ocrDto, Long userId, S3Image s3Image) {
        Optional<Menu> menuOptional = menuRepository.findByMenuNameAndBrandName(ocrDto.getTitle(), ocrDto.getBrand());
        if (menuOptional.isEmpty()) {
            // 메뉴가 존재하지 않을 경우의 처리
            return null;
        }

        Menu menu = menuOptional.get();
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(ocrDto.getExpiresAt(), formatter);
        Date expiresAt = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        Gifticon gifticon = Gifticon.builder()
                .user(user)
                .status(GifticonStatus.AVAILABLE)
                .expiresAt(expiresAt)
                .menu(menu)
                .s3Image(s3Image)
                .build();

        return gifticonRepository.save(gifticon);
    }
}