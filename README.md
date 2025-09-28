# 🎁 GiftHub - 기프티콘 통합관리 거래 플랫폼

> **최신 핀테크 기술과 AI를 활용한 차세대 기프티콘 거래 플랫폼**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/projects/jdk/21/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-Latest-red.svg)](https://redis.io/)
[![AWS S3](https://img.shields.io/badge/AWS-S3-yellow.svg)](https://aws.amazon.com/s3/)

## 📋 목차
- [프로젝트 개요](#-프로젝트-개요)
- [주요 기능](#-주요-기능)
- [기술 스택](#-기술-스택)
- [시스템 아키텍처](#-시스템-아키텍처)
- [모듈별 상세 설명](#-모듈별-상세-설명)
- [API 문서](#-api-문서)
- [설치 및 실행](#-설치-및-실행)
- [환경 설정](#-환경-설정)
- [보안 및 인증](#-보안-및-인증)
- [AI 기능](#-ai-기능)
- [실시간 기능](#-실시간-기능)
- [배포](#-배포)

## 🌟 프로젝트 개요

**GiftHub**는 기프티콘의 통합 관리와 안전한 거래를 제공하는 혁신적인 핀테크 플랫폼입니다.
AI 기반 OCR 기술, 실시간 가격 분석, 개인화된 추천 시스템을 통해 사용자에게 최고의 기프티콘 거래 경험을 제공합니다.

### 핵심 가치
- 🛡️ **안전한 거래**: 에스크로 시스템과 자동 환불 보장
- 🤖 **AI 기반 서비스**: OpenAI GPT를 활용한 OCR 및 가격 예측
- ⚡ **실시간 처리**: Redis 기반 캐싱과 FCM 푸시 알림
- 📊 **데이터 기반 인사이트**: 가격 변동 분석 및 개인화 추천
- 🔐 **엔터프라이즈급 보안**: JWT, OAuth2, Spring Security

## 🚀 주요 기능

### 1. 사용자 관리 및 인증
- **SSAFY OAuth2 통합 로그인**
- **JWT 기반 인증 시스템** (Access Token: 10분 만료)
- **신규 가입자 웰컴 보너스** (100,000원 지급)
- **사용자 프로필 관리** 및 설정

### 2. 기프티콘 관리
- **AI OCR 기프티콘 등록**: OpenAI GPT-4 Vision을 활용한 자동 정보 추출
- **기프티콘 상태 관리**: ACTIVE, USED, EXPIRED, SOLD
- **만료일 자동 추적** 및 알림
- **브랜드별 카테고리 분류**
- **이미지 업로드** (AWS S3 연동)

### 3. 스마트 거래 시스템
- **에스크로 기반 안전 거래**
- **자동 환불 시스템**
- **거래 상태 실시간 추적**
- **거래 내역 완전 감사**
- **분쟁 해결 프로세스**

### 4. AI 기반 가격 시스템
- **실시간 가격 분석** 및 예측
- **AI 추천 가격 제안**
- **가격 변동 히스토리 추적**
- **시장 평균가 대비 분석**
- **계절성 및 날씨 기반 가격 조정**

### 5. 개인화 추천 엔진
- **사용자 행동 패턴 분석**
- **AI 기반 메뉴 추천**
- **컨텍스트 인식 추천** (날씨, 시간, 위치)
- **개인화된 브랜드 추천**

### 6. 실시간 알림 시스템
- **Firebase Cloud Messaging (FCM)**
- **거래 상태 변경 알림**
- **가격 변동 알림**
- **만료 임박 알림**
- **개인화된 추천 알림**

### 7. 검색 및 필터링
- **통합 검색 시스템**
- **고급 필터링** (브랜드, 가격, 위치, 만료일)
- **인기 검색어 추적**
- **검색 히스토리 관리**

### 8. 분석 및 트래킹
- **사용자 행동 분석**
- **거래 패턴 분석**
- **성능 모니터링**
- **비즈니스 인텔리전스**

## 🛠 기술 스택

### Backend Framework
- **Spring Boot 3.5.5** - 최신 Spring 생태계
- **Spring Security** - 보안 및 인증
- **Spring Data JPA** - ORM 및 데이터베이스 접근
- **Spring Data Redis** - 캐싱 및 세션 관리
- **Spring WebFlux** - 반응형 프로그래밍

### 데이터베이스 및 캐싱
- **MySQL 8.0** - 주 데이터베이스 (ACID 트랜잭션)
- **Redis** - 캐싱, 세션 관리, 실시간 데이터
- **JPA/Hibernate** - ORM 및 데이터베이스 추상화

### 클라우드 및 인프라
- **AWS S3** - 이미지 저장 및 CDN
- **Firebase Cloud Messaging** - 푸시 알림
- **OpenWeatherMap API** - 날씨 데이터

### AI 및 머신러닝
- **OpenAI GPT-4** - OCR 및 자연어 처리
- **컨텍스트 기반 AI 추천**
- **가격 예측 알고리즘**

### 보안 및 인증
- **JWT (JSON Web Token)** - 상태 비저장 인증
- **OAuth2** - SSAFY 통합 로그인
- **HTTPS** - 전송 계층 보안
- **입력 검증** - Spring Validation

### 문서화 및 API
- **Swagger/OpenAPI 3.0** - API 문서 자동화
- **Spring REST Docs** - API 문서화

### 개발 도구
- **Java 21** - 최신 LTS 버전
- **Gradle** - 빌드 자동화
- **Lombok** - 보일러플레이트 코드 제거

## 🏗 시스템 아키텍처

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   API Gateway   │    │   Load Balancer │
│   (Mobile/Web)  │◄──►│   (Spring)      │◄──►│   (Nginx)       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                    ┌───────────┼───────────┐
                    │           │           │
        ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
        │   Auth Service  │ │ Business Logic  │ │  Notification   │
        │   (JWT/OAuth2)  │ │   (Spring Boot) │ │   (FCM/Redis)   │
        └─────────────────┘ └─────────────────┘ └─────────────────┘
                    │           │           │
        ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
        │   MySQL DB      │ │   Redis Cache   │ │   External APIs │
        │   (ACID Trans.) │ │   (Session/Data)│ │   (OpenAI/AWS)  │
        └─────────────────┘ └─────────────────┘ └─────────────────┘
```

## 📁 모듈별 상세 설명

### 🔐 Auth Module (`auth/`)
사용자 인증 및 권한 관리를 담당하는 핵심 보안 모듈

**주요 구성요소:**
- `JwtAuthenticationFilter`: JWT 토큰 기반 인증 필터
- `JwtUtil`: JWT 토큰 생성, 검증, 파싱 유틸리티
- `OAuth2SuccessHandler`: SSAFY OAuth2 로그인 성공 처리

**보안 기능:**
- HMAC-SHA256 기반 JWT 서명
- 토큰 만료 시간 관리 (10분)
- 자동 토큰 갱신 메커니즘
- CORS 및 CSRF 보호

### 🏢 Brand Module (`brand/`)
브랜드 정보 관리 및 브랜드별 메뉴 조회

**주요 기능:**
- 브랜드 정보 CRUD
- 브랜드별 메뉴 목록 조회
- 브랜드 이미지 관리
- 브랜드별 통계 제공

**핵심 엔티티:**
```java
@Entity
public class Brand {
    private Long brandId;
    private String brandName;
    private String brandImage;
    private String brandDescription;
}
```

### 🍴 Menu Module (`menu/`)
메뉴 정보 관리 및 AI 기반 가격 예측

**고급 기능:**
- **가격 히스토리 추적**: 시계열 데이터 분석
- **AI 가격 추천**: OpenAI GPT 기반 시장 분석
- **실시간 평균가 계산**: Redis 캐싱 활용
- **계절성 분석**: 날씨 API 연동

**가격 예측 알고리즘:**
```java
public class MenuService {
    // AI 기반 추천 가격 계산
    public RecommendPriceResponseDto getRecommendedPrice(Long menuId);

    // 가격 히스토리 분석
    public List<PriceHistoryResponseDto> getPriceHistory(Long menuId);
}
```

### 🎫 Gifticon Module (`gifticon/`)
기프티콘 라이프사이클 전체 관리

**상태 관리:**
- `ACTIVE`: 사용 가능한 기프티콘
- `USED`: 사용 완료된 기프티콘
- `EXPIRED`: 만료된 기프티콘
- `SOLD`: 판매된 기프티콘

**고급 기능:**
- 만료일 자동 추적 및 알림
- 사용 내역 감사 로그
- 일괄 상태 업데이트
- 이미지 메타데이터 관리

### 🔍 OCR Module (`ocr/`)
AI 기반 기프티콘 정보 자동 추출

**OpenAI GPT-4 Vision 활용:**
```java
@Service
public class OcrService {
    public GifticonOcrDto extractGifticonInfo(MultipartFile image) {
        // GPT-4 Vision을 통한 이미지 분석
        // 브랜드명, 메뉴명, 가격, 만료일 자동 추출
        // 높은 정확도의 OCR 처리
    }
}
```

**지원 정보:**
- 브랜드명 자동 인식
- 메뉴명 정확 추출
- 가격 정보 파싱
- 만료일 자동 감지
- 바코드/QR코드 인식

### 💰 Payments Module (`payments/`)
안전한 결제 및 에스크로 시스템

**에스크로 프로세스:**
1. **거래 시작**: 구매자 결제 → 에스크로 계좌
2. **기프티콘 전송**: 판매자 → 구매자
3. **확인 단계**: 구매자 기프티콘 확인
4. **정산**: 에스크로 → 판매자 계좌
5. **분쟁 처리**: 자동 환불 또는 중재

**보안 기능:**
- PCI DSS 준수 결제 처리
- 이중 인증 시스템
- 거래 암호화
- 사기 방지 알고리즘

### 📝 Post Module (`post/`)
기프티콘 거래 게시글 관리

**거래 플로우:**
```java
public enum PostStatus {
    ACTIVE,      // 거래 가능
    RESERVED,    // 예약됨
    COMPLETED,   // 거래 완료
    CANCELLED    // 거래 취소
}
```

**고급 기능:**
- 자동 가격 제안
- 거래 매칭 알고리즘
- 신뢰도 기반 우선순위
- 스팸 필터링

### 👤 User Module (`user/`)
사용자 정보 및 포인트 시스템 관리

**사용자 이벤트 시스템:**
```java
@EventListener
public class WelcomeBonusEventHandler {
    public void handleUserRegistered(UserRegisteredEvent event) {
        // 신규 가입자 10만원 보너스 지급
        paymentService.addWelcomeBonus(event.getUserId(), 100000);
    }
}
```

**포인트 시스템:**
- 가입 보너스: 100,000원
- 거래 수수료 차감
- 포인트 히스토리 추적
- 자동 정산 시스템

### 🔔 Notification Module (`notification/`)
실시간 알림 및 메시징 시스템

**알림 유형:**
- `TRANSACTION`: 거래 관련 알림
- `PRICE_ALERT`: 가격 변동 알림
- `EXPIRY_WARNING`: 만료 임박 알림
- `SYSTEM`: 시스템 공지사항

**FCM 통합:**
```java
@Service
public class NotificationService {
    public void sendPushNotification(String userId, String title, String body) {
        // Firebase Cloud Messaging을 통한 실시간 푸시
        // 플랫폼별 맞춤 메시지 전송
        // 전송 실패 시 재시도 로직
    }
}
```

### 🤖 Recommendation Module (`recommendation/`)
AI 기반 개인화 추천 시스템

**추천 알고리즘:**
- **협업 필터링**: 유사 사용자 기반 추천
- **컨텐츠 기반**: 메뉴 속성 분석
- **하이브리드 접근**: 다중 알고리즘 결합
- **컨텍스트 인식**: 날씨, 시간, 위치 고려

**실시간 추천:**
```java
@Service
public class RecommendationService {
    public List<MenuRecommendationDto> getPersonalizedRecommendations(Long userId) {
        // 사용자 구매 히스토리 분석
        // 계절성 및 날씨 데이터 고려
        // AI 모델 기반 점수 계산
        // 실시간 개인화 추천 제공
    }
}
```

### 🌤 Weather Module (`weather/`)
날씨 기반 컨텍스트 서비스

**OpenWeatherMap API 연동:**
- 실시간 날씨 정보
- 5일 예보 데이터
- 지역별 날씨 추적
- 날씨 기반 메뉴 추천

### 🔍 Search Module (`search/`)
통합 검색 및 필터링 시스템

**검색 기능:**
- 전체 텍스트 검색
- 패싯 기반 필터링
- 자동 완성
- 검색어 추천
- 검색 분석

### 📊 Tracking Module (`tracking/`)
사용자 행동 분석 및 비즈니스 인텔리전스

**트래킹 데이터:**
- 사용자 행동 패턴
- 거래 분석
- 성능 메트릭
- A/B 테스트 지원

### 🌐 Global Module (`global/`)
공통 기능 및 유틸리티

**주요 구성요소:**
- `GlobalExceptionHandler`: 전역 예외 처리
- `CursorTokenUtil`: 페이지네이션 유틸리티
- `RedisService`: Redis 추상화 레이어
- `UserIdArgumentResolver`: 사용자 ID 자동 주입

## 📚 API 문서

### Swagger UI 접근
```
http://localhost:8080/swagger-ui.html
```

### 주요 API 엔드포인트

#### 인증 API
```http
POST /auth/login          # OAuth2 로그인
POST /auth/refresh        # 토큰 갱신
POST /auth/logout         # 로그아웃
```

#### 기프티콘 API
```http
GET    /gifticons                    # 기프티콘 목록 조회
POST   /gifticons                    # 기프티콘 등록
GET    /gifticons/{id}               # 기프티콘 상세 조회
PUT    /gifticons/{id}               # 기프티콘 수정
DELETE /gifticons/{id}               # 기프티콘 삭제
POST   /gifticons/{id}/use           # 기프티콘 사용
```

#### OCR API
```http
POST /ocr/extract         # 이미지에서 기프티콘 정보 추출
```

#### 거래 API
```http
GET  /posts               # 거래 게시글 목록
POST /posts               # 거래 게시글 작성
GET  /posts/{id}          # 거래 게시글 상세
PUT  /posts/{id}/offer    # 거래 제안
```

#### 결제 API
```http
POST /payments/purchase   # 구매 결제
POST /payments/escrow     # 에스크로 거래
GET  /payments/history    # 결제 내역
```

## 🚀 설치 및 실행

### 사전 요구사항
- **Java 21+**
- **MySQL 8.0+**
- **Redis 6.0+**
- **Gradle 8.0+**

### 1. 레포지토리 클론
```bash
git clone <repository-url>
cd gifthub
```

### 2. 데이터베이스 설정
```sql
CREATE DATABASE gifthub;
CREATE USER 'gifthub'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON gifthub.* TO 'gifthub'@'localhost';
```

### 3. Redis 설치 및 실행
```bash
# Ubuntu/Debian
sudo apt install redis-server
sudo systemctl start redis

# macOS
brew install redis
brew services start redis

# Docker
docker run -d -p 6379:6379 redis:latest
```

### 4. 환경 변수 설정
`.env` 파일 생성:
```env
# 데이터베이스 설정
DATABASE_URL=jdbc:mysql://localhost:3306/gifthub
DATABASE_USERNAME=gifthub
DATABASE_PASSWORD=password

# Redis 설정
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# JWT 설정
JWT_SECRET=your-super-secret-jwt-key-here

# OAuth2 설정
SSAFY_CLIENT_ID=your-ssafy-client-id
SSAFY_CLIENT_SECRET=your-ssafy-client-secret
AUTHORIZATION_URL=https://auth.ssafy.com/oauth/authorize
TOKEN_URL=https://auth.ssafy.com/oauth/token
USER_INFO_URI=https://auth.ssafy.com/api/user

# AWS S3 설정
S3_BUCKET=your-s3-bucket
S3_ACCESS_KEY=your-s3-access-key
S3_SECRET_KEY=your-s3-secret-key

# OpenAI API 설정
OCR_OPENAI_API_KEY=your-openai-api-key

# Firebase 설정
FIREBASE_KEY_B64=your-firebase-key-base64

# 날씨 API 설정
WEATHER_API_KEY=your-weather-api-key

# URL 설정
FRONTEND_URL=https://your-frontend-domain.com
BACKEND_URL=https://your-backend-domain.com
```

### 5. 애플리케이션 빌드 및 실행
```bash
# 빌드
./gradlew build

# 실행
./gradlew bootRun

# 또는 JAR 파일 실행
java -jar build/libs/gifthub-0.0.1-SNAPSHOT.jar
```

### 6. 애플리케이션 확인
```bash
curl http://localhost:8080/actuator/health
```

## ⚙️ 환경 설정

### 프로필별 설정
```yaml
# application-dev.yml (개발 환경)
spring:
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true

# application-prod.yml (운영 환경)
spring:
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
```

### JVM 튜닝 옵션
```bash
java -Xms2g -Xmx4g -XX:+UseG1GC \
     -XX:+UseStringDeduplication \
     -jar gifthub.jar
```

## 🔒 보안 및 인증

### JWT 토큰 구조
```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "user123",
    "iss": "gifthub",
    "exp": 1640995200,
    "iat": 1640908800
  }
}
```

### OAuth2 플로우
1. **인증 요청**: 클라이언트 → SSAFY 인증 서버
2. **권한 부여**: 사용자 → SSAFY 인증 서버
3. **인증 코드 반환**: SSAFY → 클라이언트
4. **토큰 요청**: 클라이언트 → GiftHub 서버
5. **JWT 토큰 발급**: GiftHub → 클라이언트

### 보안 헤더 설정
```java
@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        return http
            .headers(headers -> headers
                .frameOptions().deny()
                .contentTypeOptions().and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)
                    .includeSubdomains(true)))
            .build();
    }
}
```

## 🤖 AI 기능

### OCR 처리 파이프라인
```mermaid
graph LR
    A[이미지 업로드] --> B[전처리]
    B --> C[OpenAI GPT-4 Vision]
    C --> D[텍스트 추출]
    D --> E[정보 파싱]
    E --> F[검증 및 정제]
    F --> G[구조화된 데이터]
```

### 추천 시스템 알고리즘
```java
public class RecommendationEngine {
    public List<Recommendation> generateRecommendations(User user) {
        // 1. 사용자 프로필 분석
        UserProfile profile = analyzeUserProfile(user);

        // 2. 컨텍스트 정보 수집
        Context context = gatherContext(user.getLocation(), getCurrentWeather());

        // 3. 협업 필터링
        List<Recommendation> collaborative = collaborativeFiltering(user);

        // 4. 컨텐츠 기반 필터링
        List<Recommendation> contentBased = contentBasedFiltering(profile);

        // 5. 하이브리드 추천
        return hybridRecommendation(collaborative, contentBased, context);
    }
}
```

## ⚡ 실시간 기능

### Redis 캐싱 전략
```java
@Service
public class CacheService {
    @Cacheable(value = "menuPrices", key = "#menuId")
    public MenuPrice getMenuPrice(Long menuId) {
        // 메뉴 가격 캐싱 (TTL: 1시간)
    }

    @CacheEvict(value = "menuPrices", key = "#menuId")
    public void evictMenuPrice(Long menuId) {
        // 가격 변동 시 캐시 무효화
    }
}
```

### 실시간 알림 시스템
```java
@Component
public class NotificationDispatcher {
    @Async
    public void sendRealTimeNotification(Long userId, NotificationDto notification) {
        // FCM을 통한 즉시 푸시 전송
        fcmService.sendPushNotification(userId, notification);

        // WebSocket을 통한 실시간 업데이트
        websocketService.sendToUser(userId, notification);

        // 알림 히스토리 저장
        notificationService.saveNotification(userId, notification);
    }
}
```

## 📈 모니터링 및 로깅

### 애플리케이션 메트릭
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
```

### 로깅 설정
```yaml
logging:
  level:
    com.ssafy.fintech.gifthub: INFO
    org.springframework.security: DEBUG
  pattern:
    console: "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
```

## 🚀 배포

### Docker 컨테이너화
```dockerfile
FROM openjdk:21-jre-slim

COPY build/libs/gifthub-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Docker Compose 설정
```yaml
version: '3.8'
services:
  gifthub:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      - mysql
      - redis

  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: gifthub
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:latest
    ports:
      - "6379:6379"

volumes:
  mysql_data:
```

### CI/CD 파이프라인
```bash
#!/bin/bash
# deploy.sh

echo "Starting deployment..."

# 1. 애플리케이션 빌드
./gradlew clean build

# 2. Docker 이미지 빌드
docker build -t gifthub:latest .

# 3. 기존 컨테이너 중지 및 제거
docker stop gifthub || true
docker rm gifthub || true

# 4. 새 컨테이너 실행
docker run -d \
  --name gifthub \
  -p 8080:8080 \
  --env-file .env \
  gifthub:latest

echo "Deployment completed!"
```

## 🔧 트러블슈팅

### 일반적인 문제 해결

**1. JWT 토큰 만료 오류**
```bash
# 토큰 갱신 API 호출
curl -X POST http://localhost:8080/auth/refresh \
  -H "Authorization: Bearer <refresh-token>"
```

**2. Redis 연결 오류**
```bash
# Redis 서비스 상태 확인
redis-cli ping

# Redis 연결 설정 확인
redis-cli -h localhost -p 6379 auth <password>
```

**3. 데이터베이스 연결 문제**
```sql
-- 연결 권한 확인
SHOW GRANTS FOR 'gifthub'@'localhost';

-- 데이터베이스 접근 테스트
SELECT 1;
```
