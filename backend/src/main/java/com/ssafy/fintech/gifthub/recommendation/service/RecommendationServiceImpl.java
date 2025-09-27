package com.ssafy.fintech.gifthub.recommendation.service;

import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.recommendation.dto.MenuRecommendationDto;
import com.ssafy.fintech.gifthub.recommendation.dto.RecommendationRequestDto;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationServiceImpl implements RecommendationService {

    private final PostRepository postRepository;
    private final ContextAnalysisService contextAnalysisService;
    private final UserRepository userRepository;
    private final S3Service s3Service;

    @Override
    public SliceResponseDto<MenuRecommendationDto> getContextualRecommendations(
            RecommendationRequestDto request, String cursor, int limit) {

        // 사용자 정보 조회 (로그인된 경우)
        User user = null;
        String userInfo = "Guest";
        if (request.getUserId() != null) {
            user = userRepository.findById(request.getUserId()).orElse(null);
            if (user != null) {
                userInfo = String.format("%s(%s)", user.getName(), user.getEmail());
            }
        }

        log.info("Generating contextual recommendations for: {}, cursor: {}, limit: {}",
                userInfo, cursor, limit);

        // 추천 점수 기반 페이지네이션을 위해 충분한 데이터를 가져옴
        int fetchLimit = Math.max(limit * 5, 100); // 더 많은 데이터를 가져와서 정확한 페이지네이션 구현
        Pageable pageable = PageRequest.of(0, fetchLimit);

        boolean filterByBrand = request.getBrandId() != null;
        Slice<Post> postSlice;

        // 첫 페이지는 단순히 데이터를 가져옴 (커서 무시)
        if (filterByBrand) {
            postSlice = postRepository.findByBrandIdAndIsActiveTrueOrderByRecommendationScore(request.getBrandId(), pageable);
        } else {
            postSlice = postRepository.findByIsActiveTrueOrderByRecommendationScore(pageable);
        }

        log.info("Found {} active posts for recommendation", postSlice.getNumberOfElements());

        // 컨텍스트별 가중치 계산
        Map<String, Double> timeWeights = contextAnalysisService.getTimeBasedWeights(request.getHour());
        Map<String, Double> weatherWeights = contextAnalysisService.getWeatherBasedWeights(request.getWeather());
        Map<String, Double> genderWeights = contextAnalysisService.getGenderBasedWeights(request.getGender());

        // 모든 데이터에 추천 점수 계산 및 정렬
        List<MenuRecommendationDto> allRecommendations = postSlice.getContent().stream()
                .map(post -> calculatePostScore(post, timeWeights, weatherWeights, genderWeights))
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore())) // 높은 점수부터 정렬
                .toList();

        // 커서 기반으로 시작 위치 결정
        int startIndex = 0;
        CursorTokenUtil.Payload payload = CursorTokenUtil.decodeOrNull(cursor);
        if (payload != null) {
            double cursorScore = payload.k1AsDouble();
            Long cursorId = payload.k2();

            // 커서에 해당하는 아이템을 찾은 후, 그 다음부터 시작
            for (int i = 0; i < allRecommendations.size(); i++) {
                MenuRecommendationDto item = allRecommendations.get(i);
                // 커서와 정확히 일치하는 아이템을 찾으면 그 다음부터 시작
                if (Math.abs(item.getScore() - cursorScore) < 0.0001 &&
                    item.getPostId().equals(cursorId)) {
                    startIndex = i + 1;
                    break;
                }
                // 점수가 더 낮아지면 (내림차순이므로) 해당 지점부터 시작
                else if (item.getScore() < cursorScore) {
                    startIndex = i;
                    break;
                }
            }
        }

        // 요청된 limit만큼 잘라내기
        List<MenuRecommendationDto> recommendations = allRecommendations.stream()
                .skip(startIndex)
                .limit(limit)
                .collect(Collectors.toList());

        // 다음 페이지 커서 생성
        String nextCursor = null;
        if (startIndex + limit < allRecommendations.size() && !recommendations.isEmpty()) {
            MenuRecommendationDto lastItem = recommendations.getLast();
            nextCursor = CursorTokenUtil.encodeRecommendation(lastItem.getScore(), lastItem.getPostId());
        }

        return SliceResponseDto.of(nextCursor, recommendations);
    }

    private MenuRecommendationDto calculatePostScore(Post post,
                                                   Map<String, Double> timeWeights,
                                                   Map<String, Double> weatherWeights,
                                                   Map<String, Double> genderWeights) {

        Menu menu = post.getGifticon().getMenu();
        double baseScore = 1.0;
        double contextScore = 1.0;
        StringBuilder reasonBuilder = new StringBuilder();

        // 컨텍스트 기반 점수 계산 (기존 로직)
        String menuText = (menu.getName() + " " + menu.getDescription() + " " + menu.getTitle()).toLowerCase();

        for (Map.Entry<String, Double> entry : timeWeights.entrySet()) {
            if (menuText.contains(entry.getKey().toLowerCase())) {
                contextScore += entry.getValue();
                reasonBuilder.append("시간대 적합(").append(entry.getKey()).append(") ");
            }
        }

        for (Map.Entry<String, Double> entry : weatherWeights.entrySet()) {
            if (menuText.contains(entry.getKey().toLowerCase())) {
                contextScore += entry.getValue();
                reasonBuilder.append("날씨 적합(").append(entry.getKey()).append(") ");
            }
        }

        for (Map.Entry<String, Double> entry : genderWeights.entrySet()) {
            if (menuText.contains(entry.getKey().toLowerCase())) {
                contextScore += entry.getValue();
                reasonBuilder.append("선호도 반영(").append(entry.getKey()).append(") ");
            }
        }

        // 거래글 기반 추가 점수 계산
        double tradeScore = calculateTradeScore(post, reasonBuilder);

        double finalScore = baseScore * contextScore * tradeScore;

        // 할인율 계산
        int originalPrice = menu.getPrice();
        int actualPrice = post.getPrice();
        int discountRate = (int) (((double) (originalPrice - actualPrice) / originalPrice) * 100);

        String imageUrl = menu.getS3Image() != null ?
                s3Service.getPresignedUrl(menu.getS3Image().getBucket(), menu.getS3Image().getS3Key()) : null;

        return MenuRecommendationDto.builder()
                .menuId(menu.getId())
                .menuName(menu.getName())
                .menuDescription(menu.getDescription())
                .originalPrice(originalPrice)
                .brandName(menu.getBrand() != null ? menu.getBrand().getName() : "Unknown")
                .imageUrl(imageUrl)
                .score(finalScore)
                .reason(reasonBuilder.toString().trim())
                .postId(post.getId())
                .actualPrice(actualPrice)
                .discountRate(Math.max(0, discountRate))
                .expiresAt(post.getGifticon().getExpiresAt())
                .sellerName(post.getSeller().getName())
                .build();
    }

    private double calculateTradeScore(Post post, StringBuilder reasonBuilder) {
        double tradeScore = 1.0;

        // 1. 할인율 기반 점수 (할인율이 높을수록 높은 점수)
        int originalPrice = post.getGifticon().getMenu().getPrice();
        int actualPrice = post.getPrice();
        if (actualPrice < originalPrice) {
            double discountRatio = (double) (originalPrice - actualPrice) / originalPrice;
            tradeScore += discountRatio * 2.0; // 할인율에 따른 보너스
            reasonBuilder.append("할인 혜택(").append((int)(discountRatio * 100)).append("%) ");
        }

        // 2. 유효기간 기반 점수 (유효기간이 너무 짧으면 감점)
        LocalDate expiresAt = post.getGifticon().getExpiresAt();
        LocalDate today = LocalDate.now();
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, expiresAt);

        if (daysUntilExpiry < 3) {
            tradeScore *= 0.7; // 3일 이하면 감점
            reasonBuilder.append("유효기간 주의 ");
        } else if (daysUntilExpiry >= 30) {
            tradeScore += 0.3; // 30일 이상이면 가점
            reasonBuilder.append("여유있는 유효기간 ");
        }

        // 3. 최신 거래글 가점 (24시간 이내 등록)
        long hoursAgo = ChronoUnit.HOURS.between(post.getCreatedAt(),
                java.time.LocalDateTime.now());
        if (hoursAgo <= 24) {
            tradeScore += 0.2;
            reasonBuilder.append("신규 등록 ");
        }

        return tradeScore;
    }
}