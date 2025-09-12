package com.ssafy.fintech.gifthub.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${ocr.openai.api.url}")
    private String openaiApiUrl;

    @Value("${ocr.openai.api.key}")
    private String openaiApiKey;

    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl(openaiApiUrl)
                .defaultHeader("Authorization", "Bearer " + openaiApiKey)
                .build();
    }
}
