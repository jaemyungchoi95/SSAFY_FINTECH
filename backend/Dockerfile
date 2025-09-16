FROM openjdk:21-jdk-slim

WORKDIR /app

COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

RUN chmod +x ./gradlew

COPY src src

RUN ./gradlew bootJar

EXPOSE 8080

CMD ["java", "-jar", "build/libs/gifthub-0.0.1-SNAPSHOT.jar"]