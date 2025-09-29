package com.ssafy.fintech.gifthub.personalization.service;

import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.recommendation.dto.MenuRecommendationDto;
import com.ssafy.fintech.gifthub.recommendation.dto.RecommendationRequestDto;
import com.ssafy.fintech.gifthub.recommendation.service.ContextAnalysisService;
import com.ssafy.fintech.gifthub.recommendation.service.RecommendationService;
import com.ssafy.fintech.gifthub.recommendation.service.RecommendationServiceImpl;
import com.ssafy.fintech.gifthub.tracking.event.RecommendationViewEvent;
import com.ssafy.fintech.gifthub.tracking.service.UserActionService;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import com.ssafy.fintech.gifthub.weather.service.WeatherService;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Primary
@Slf4j
public class PersonalizedRecommendationService extends RecommendationServiceImpl implements RecommendationService {

    private final DynamicWeightService dynamicWeightService;
    private final ApplicationEventPublisher eventPublisher;
    private final WeatherService weatherService;
    private final UserActionService userActionService;

    public PersonalizedRecommendationService(PostRepository postRepository,
                                           ContextAnalysisService contextAnalysisService,
                                           UserRepository userRepository,
                                           S3Service s3Service,
                                           DynamicWeightService dynamicWeightService,
                                           ApplicationEventPublisher eventPublisher,
                                           WeatherService weatherService,
                                           UserActionService userActionService) {
        super(postRepository, contextAnalysisService, userRepository, s3Service);
        this.dynamicWeightService = dynamicWeightService;
        this.eventPublisher = eventPublisher;
        this.weatherService = weatherService;
        this.userActionService = userActionService;
    }

    @Override
    public SliceResponseDto<MenuRecommendationDto> getContextualRecommendations(
            RecommendationRequestDto request, String cursor, int limit) {

        String sessionId = generateSessionId(request.getUserId());

        log.info("=== 개인화 추천 시작 ===");
        log.info("User ID: {}, Context: {}", request.getUserId(), buildContext(request));

        String context = buildContext(request);
        Map<String, Double> personalizedWeights = dynamicWeightService
                .calculatePersonalizedWeights(request.getUserId(), context);

        log.info("개인화 가중치 개수: {}", personalizedWeights.size());
        if (!personalizedWeights.isEmpty()) {
            Map<String, Double> top5Weights = personalizedWeights.entrySet().stream()
                    .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                    .limit(5)
                    .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        java.util.LinkedHashMap::new));
            log.info("개인화 가중치 상위 5개: {}", top5Weights);
        }

        SliceResponseDto<MenuRecommendationDto> recommendations =
                getRecommendationsWithPersonalizedWeights(request, cursor, limit, personalizedWeights);

        // 실시간 메트릭 수집
        collectRecommendationMetrics(request, recommendations, personalizedWeights);

        log.info("=== 개인화 추천 완료 ===");
        publishRecommendationEvent(request.getUserId(), sessionId, recommendations);

        return recommendations;
    }

    private SliceResponseDto<MenuRecommendationDto> getRecommendationsWithPersonalizedWeights(
            RecommendationRequestDto request, String cursor, int limit,
            Map<String, Double> personalizedWeights) {

        // 날씨 정보를 포함한 새로운 요청 DTO 생성
        String weather = weatherService.getCurrentWeather(request.getLocation());
        RecommendationRequestDto enhancedRequest = RecommendationRequestDto.builder()
                .userId(request.getUserId())
                .location(request.getLocation())
                .hour(request.getHour())
                .weather(weather)
                .brandId(request.getBrandId())
                .gender(request.getGender())
                .limit(request.getLimit())
                .build();

        SliceResponseDto<MenuRecommendationDto> baseRecommendations =
                super.getContextualRecommendations(enhancedRequest, cursor, limit);

        if (personalizedWeights.isEmpty() || request.getUserId() == null) {
            return baseRecommendations;
        }

        List<MenuRecommendationDto> personalizedRecommendations = baseRecommendations.items().stream()
                .map(recommendation -> enhanceWithPersonalization(recommendation, personalizedWeights))
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .collect(Collectors.toList());

        return SliceResponseDto.of(baseRecommendations.cursor(), personalizedRecommendations);
    }

    private MenuRecommendationDto enhanceWithPersonalization(MenuRecommendationDto recommendation,
                                                           Map<String, Double> personalizedWeights) {
        double originalScore = recommendation.getScore();
        double personalizationBoost = calculatePersonalizationBoost(recommendation, personalizedWeights);

        double finalScore = originalScore * personalizationBoost;

        log.debug("개인화 적용 - 메뉴: {}, 원점수: {}, 부스트: {}, 최종점수: {}",
                recommendation.getMenuName(),
                String.format("%.6f", originalScore),
                String.format("%.6f", personalizationBoost),
                String.format("%.6f", finalScore));

        String enhancedReason = recommendation.getReason();
        if (personalizationBoost > 1.1) {
            enhancedReason += " 개인화 추천";
            log.info("개인화 부스트 적용됨 - 메뉴: {}, 부스트 배수: {}",
                    recommendation.getMenuName(), String.format("%.2f", personalizationBoost));
        }

        return MenuRecommendationDto.builder()
                .menuId(recommendation.getMenuId())
                .menuName(recommendation.getMenuName())
                .menuDescription(recommendation.getMenuDescription())
                .originalPrice(recommendation.getOriginalPrice())
                .brandName(recommendation.getBrandName())
                .imageUrl(recommendation.getImageUrl())
                .score(finalScore)
                .reason(enhancedReason)
                .postId(recommendation.getPostId())
                .actualPrice(recommendation.getActualPrice())
                .discountRate(recommendation.getDiscountRate())
                .expiresAt(recommendation.getExpiresAt())
                .sellerName(recommendation.getSellerName())
                .build();
    }

    private double calculatePersonalizationBoost(MenuRecommendationDto recommendation,
                                               Map<String, Double> personalizedWeights) {
        double boost = 1.0;
        int matchCount = 0;

        String menuText = (recommendation.getMenuName() + " " +
                          recommendation.getMenuDescription() + " " +
                          recommendation.getBrandName()).toLowerCase();

        log.debug("키워드 매칭 분석 - 메뉴: {}, 메뉴텍스트: '{}'",
                recommendation.getMenuName(), menuText);

        for (Map.Entry<String, Double> entry : personalizedWeights.entrySet()) {
            if (menuText.contains(entry.getKey().toLowerCase())) {
                double weightContribution = entry.getValue() * 0.1;
                boost += weightContribution;
                matchCount++;

                log.debug("키워드 매칭됨 - 키워드: '{}', 가중치: {}, 기여도: {}, 누적부스트: {}",
                        entry.getKey(),
                        String.format("%.3f", entry.getValue()),
                        String.format("%.3f", weightContribution),
                        String.format("%.3f", boost));
            }
        }

        double finalBoost = Math.min(boost, 2.0);

        log.debug("부스트 계산 완료 - 메뉴: {}, 매칭개수: {}, 계산부스트: {}, 최종부스트: {}",
                recommendation.getMenuName(), matchCount,
                String.format("%.3f", boost),
                String.format("%.3f", finalBoost));

        return finalBoost;
    }


    private String buildContext(RecommendationRequestDto request) {
        StringBuilder context = new StringBuilder();

        // 날씨 정보를 자동으로 조회
        String weather = weatherService.getCurrentWeather(request.getLocation());
        context.append("weather:").append(weather).append(",");

        if (request.getGender() != null) {
            context.append("gender:").append(request.getGender()).append(",");
        }
        if (request.getLocation() != null) {
            context.append("location:").append(request.getLocation()).append(",");
        }

        context.append("hour:").append(request.getHour());

        return context.toString();
    }

    private void publishRecommendationEvent(Long userId, String sessionId,
                                          SliceResponseDto<MenuRecommendationDto> recommendations) {
        if (userId != null) {
            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("recommendationCount", String.valueOf(recommendations.items().size()));
            additionalData.put("hasNext", String.valueOf(recommendations.cursor() != null));

            RecommendationViewEvent event = new RecommendationViewEvent(
                    this,
                    sessionId,
                    userId,
                    recommendations.items().size(),
                    "personalized",
                    additionalData
            );

            eventPublisher.publishEvent(event);
            log.debug("Published recommendation view event for user: {}", userId);
        }
    }

    private void collectRecommendationMetrics(RecommendationRequestDto request,
                                         SliceResponseDto<MenuRecommendationDto> recommendations,
                                         Map<String, Double> personalizedWeights) {
        try {
            Map<String, Object> metricsData = new HashMap<>();
            metricsData.put("userId", String.valueOf(request.getUserId()));
            metricsData.put("context", buildContext(request));
            metricsData.put("recommendationCount", String.valueOf(recommendations.items().size()));
            metricsData.put("hasPersonalization", String.valueOf(!personalizedWeights.isEmpty()));
            metricsData.put("personalizedWeightCount", String.valueOf(personalizedWeights.size()));

            // 개인화 적용된 추천 개수 계산
            long personalizedCount = recommendations.items().stream()
                    .mapToLong(rec -> rec.getReason().contains("개인화 추천") ? 1 : 0)
                    .sum();

            metricsData.put("personalizedRecommendationCount", String.valueOf(personalizedCount));
            metricsData.put("personalizationRate", String.valueOf(
                    !recommendations.items().isEmpty() ?
                            (double) personalizedCount / recommendations.items().size() : 0.0));

            // 평균 점수 계산
            double avgScore = recommendations.items().stream()
                    .mapToDouble(MenuRecommendationDto::getScore)
                    .average()
                    .orElse(0.0);
            metricsData.put("averageScore", String.valueOf(avgScore));

            // 상위 3개 브랜드
            String topBrands = recommendations.items().stream()
                    .limit(3)
                    .map(MenuRecommendationDto::getBrandName)
                    .collect(Collectors.joining(","));
            metricsData.put("topBrands", topBrands);

            // 실시간 메트릭 수집
            userActionService.trackRealTimeMetrics("recommendation_served", metricsData);

            log.debug("Collected recommendation metrics for user: {} with {} items",
                    request.getUserId(), recommendations.items().size());

        } catch (Exception e) {
            log.error("Failed to collect recommendation metrics for user: {}", request.getUserId(), e);
        }
    }

    private String generateSessionId(Long userId) {
        return "session_" + (userId != null ? userId : "guest") + "_" + System.currentTimeMillis() +
               "_" + UUID.randomUUID().toString().substring(0, 8);
    }
}