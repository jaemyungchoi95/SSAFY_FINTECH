package com.ssafy.fintech.gifthub.gifticon.service;

import com.ssafy.fintech.gifthub.gifticon.dto.GifticonDto;
import com.ssafy.fintech.gifthub.gifticon.dto.GifticonQueryResultDto;
import com.ssafy.fintech.gifthub.gifticon.dto.GifticonStatusCountResponseDto;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.menu.repository.MenuRepository;
import com.ssafy.fintech.gifthub.ocr.dto.GifticonOcrDto;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.s3image.repository.S3ImageRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GifticonServiceImpl implements GifticonService {

    private final GifticonRepository gifticonRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;
    private final S3ImageRepository s3ImageRepository;
    private final S3Service s3Service;

    @Override
    @Transactional
    public void saveGifticon(GifticonOcrDto ocrDto, Long userId, S3Image s3Image) {
        Menu menu = menuRepository.findFirstByMenuNameAndBrandName(ocrDto.getTitle(), ocrDto.getBrand())
                .orElseThrow(() -> CustomException.of(ErrorCode.BRAND_TITLE_NOT_MATCHED));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate expiresAt = LocalDate.parse(ocrDto.getExpiryDate(), formatter);
        S3Image managedS3Image = s3ImageRepository.save(s3Image);
        Gifticon gifticon = Gifticon.builder()
                .user(user)
                .status(GifticonStatus.AVAILABLE)
                .expiresAt(expiresAt)
                .menu(menu)
                .s3Image(managedS3Image)
                .build();
        gifticonRepository.save(gifticon);
    }

    @Override
    public GifticonStatusCountResponseDto getGifticonCountsByStatus(Long userId) {
        Long availableCount = gifticonRepository.countByUserIdAndStatus(userId, GifticonStatus.AVAILABLE);
        Long forSaleCount = gifticonRepository.countByUserIdAndStatus(userId, GifticonStatus.FOR_SALE);
        Long usedCount = gifticonRepository.countByUserIdAndStatus(userId, GifticonStatus.USED);
        return GifticonStatusCountResponseDto.create(availableCount, forSaleCount, usedCount);
    }

    @Override
    public SliceResponseDto<GifticonDto> getGifticons(
            Long userId,
            String cursor,
            int limit,
            GifticonStatus status
    ) {
        CursorTokenUtil.Payload payload = CursorTokenUtil.decodeOrNull(cursor);
        List<GifticonQueryResultDto> queryResults;

        switch (status) {
            case AVAILABLE, USED -> {
                LocalDate cursorDate = (payload != null) ? payload.k1AsDate() : null;
                Long cursorId = (payload != null) ? payload.k2() : null;
                queryResults = gifticonRepository.findByUserIdAndStatusOrderByExpiresAtAsc(userId, status, cursorDate, cursorId, PageRequest.of(0, limit));
            }
            case FOR_SALE -> {
                LocalDateTime cursorDateTime = (payload != null) ? payload.k1AsDateTime() : null;
                Long cursorId = (payload != null) ? payload.k2() : null;
                queryResults = gifticonRepository.findForSaleByUserIdOrderByCreatedAtDesc(userId, cursorDateTime, cursorId, PageRequest.of(0, limit));
            }
            default -> throw new IllegalArgumentException("Unsupported status: " + status);
        }

        List<GifticonDto> gifticonDtos = queryResults.stream()
                .map(dto -> {
                    String presignedUrl = s3Service.getPresignedUrl(dto.getBucket(), dto.getS3Key());
                    return GifticonDto.from(dto, presignedUrl);
                })
                .collect(Collectors.toList());

        String nextCursor = null;
        if (queryResults.size() == limit) {
            GifticonQueryResultDto lastItem = queryResults.get(queryResults.size() - 1);
            switch (status) {
                case AVAILABLE, USED ->
                        nextCursor = CursorTokenUtil.encodeExpiry(lastItem.getExpiresAt(), lastItem.getGifticonId());
                case FOR_SALE ->
                        nextCursor = CursorTokenUtil.encodeLatest(lastItem.getCreatedAt(), lastItem.getPostId());
            }
        }

        return SliceResponseDto.of(nextCursor, gifticonDtos);
    }

    @Override
    public List<GifticonDto> getMyGifticonsByBrand(Long userId, String brandName) {
        List<GifticonQueryResultDto> queryResults = gifticonRepository.findByUserIdAndBrandName(userId, brandName);

        return queryResults.stream()
                .map(dto -> {
                    String presignedUrl = s3Service.getPresignedUrl(dto.getBucket(), dto.getS3Key());
                    return GifticonDto.from(dto, presignedUrl);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void useGifticon(String gifticonId, Long userId) {
        Gifticon gifticon = gifticonRepository.findById(Long.valueOf(gifticonId))
                .orElseThrow(() -> CustomException.of(ErrorCode.GIFTICON_NOT_FOUND));
        if (!gifticon.getUser().getId().equals(userId)) {
            throw CustomException.of(ErrorCode.GIFTICON_ACCESS_DENIED);
        }
        gifticon.use();
        gifticonRepository.save(gifticon);
    }
}