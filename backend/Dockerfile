# Build stage
FROM mcr.microsoft.com/openjdk/jdk:21-ubuntu AS builder

WORKDIR /app

# Gradle 래퍼와 설정 파일들 먼저 복사 (의존성 캐싱을 위해)
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

RUN chmod +x ./gradlew

# 의존성 다운로드 (코드 변경 시에도 캐시됨)
RUN ./gradlew dependencies --no-daemon

# 소스 코드 복사
COPY src src

# 빌드 실행
RUN ./gradlew bootJar --no-daemon

# Runtime stage
FROM mcr.microsoft.com/openjdk/jdk:21-ubuntu

WORKDIR /app

# 빌드된 JAR 파일만 복사
COPY --from=builder /app/build/libs/gifthub-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]