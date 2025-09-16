package com.ssafy.fintech.gifthub.gifticon.service;

import com.ssafy.fintech.gifthub.gifticon.dto.GifticonStatusCountResponseDto;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.menu.repository.MenuRepository;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.s3image.repository.S3ImageRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GifticonServiceImpl implements GifticonService {

    private final GifticonRepository gifticonRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;
    private final S3ImageRepository s3ImageRepository;

    @Override
    @Transactional
    public void saveGifticon(GifticonOcrDto ocrDto, Long userId, S3Image s3Image) {
        Optional<Menu> menuOptional = menuRepository.findFirstByMenuNameAndBrandName(ocrDto.getTitle(), ocrDto.getBrand());
        if (menuOptional.isEmpty()) {
            throw CustomException.of(ErrorCode.BRAND_TITLE_NOT_MATCHED);
        }

        Menu menu = menuOptional.get();
        User user = userRepository.findById(userId).orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(ocrDto.getExpiresAt(), formatter);
        Date expiresAt = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // Save S3Image first to ensure it's managed
        S3Image managedS3Image = s3ImageRepository.save(s3Image);

        Gifticon gifticon = Gifticon.builder()
                .user(user)
                .status(GifticonStatus.AVAILABLE)
                .expiresAt(expiresAt)
                .menu(menu)
                .s3Image(managedS3Image) // Use the managed S3Image
                .build();

        gifticonRepository.save(gifticon);
    }

    @Override
    public GifticonStatusCountResponseDto getGifticonCountsByStatus(Long userId) {
        Long availableCount = gifticonRepository.countByUser_IdAndStatus(userId, GifticonStatus.AVAILABLE);
        Long forSaleCount = gifticonRepository.countByUser_IdAndStatus(userId, GifticonStatus.FOR_SALE);
        Long usedCount = gifticonRepository.countByUser_IdAndStatus(userId, GifticonStatus.USED);
        return GifticonStatusCountResponseDto.create(availableCount, forSaleCount, usedCount);
    }
}
