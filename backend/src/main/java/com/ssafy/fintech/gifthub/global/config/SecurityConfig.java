package com.ssafy.fintech.gifthub.global.config;

import com.ssafy.fintech.gifthub.auth.filter.JwtAuthenticationFilter;
import com.ssafy.fintech.gifthub.auth.handler.OAuth2SuccessHandler;
import com.ssafy.fintech.gifthub.auth.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // 퍼블릭 엔드포인트 (인증 없이 접근 가능)
    private static final String[] PUBLIC_ENDPOINTS = {
            "/"
            , "/api/brands"
            , "/api/gifticons"
            , "/api/posts/**"
            , "/api/posts/brand/**"
            , "/api/menus"
            , "/api/recommendations"
            // Swagger UI 경로들
            , "/swagger-ui/**"
            , "/swagger-ui.html"
            , "/api-docs/**"
            , "/v3/api-docs/**"
            , "/api/search"
    };

    // OAuth2 전용 엔드포인트
    private static final String[] OAUTH2_ENDPOINTS = {
            "/login/**", "/oauth2/**"
    };

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                         CustomOAuth2UserService customOAuth2UserService,
                                         OAuth2SuccessHandler oAuth2SuccessHandler,
                                         JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                // 퍼블릭 엔드포인트 (인증 없음)
                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                // OAuth2 엔드포인트 (OAuth 처리)
                .requestMatchers(OAUTH2_ENDPOINTS).permitAll()
                // API 엔드포인트 (JWT 인증 필요)
                .requestMatchers("/api/**").authenticated()
                // 기타 경로
                .anyRequest().permitAll()
            )
            // JWT 필터를 가장 먼저 실행
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            // OAuth2 로그인 설정 (OAuth2 경로에서만 동작)
            .oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                .successHandler(oAuth2SuccessHandler)
            )
            // 인증 실패 시 처리 (API만 401, OAuth2는 리다이렉트)
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) -> {
                    String requestURI = request.getRequestURI();
                    if (requestURI.startsWith("/api/")) {
                        // API 요청은 JSON 401 응답
                        response.setContentType("application/json;charset=UTF-8");
                        response.setStatus(401);
                        response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"인증되지 않았습니다.\"}");
                    } else {
                        // 기타 요청은 OAuth2 리다이렉트
                        response.sendRedirect("/oauth2/authorization/ssafy");
                    }
                })
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}