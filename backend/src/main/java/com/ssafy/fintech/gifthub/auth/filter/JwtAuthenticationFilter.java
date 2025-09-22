package com.ssafy.fintech.gifthub.auth.filter;

import com.ssafy.fintech.gifthub.auth.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        log.info("JWT Filter executed for path: {}", requestURI);

        // OAuth2 경로는 JWT 필터 건너뛰기
        if (isOAuth2Path(requestURI)) {
            log.info("Skipping JWT filter for OAuth2 path: {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractTokenFromRequest(request);
        log.info("Extracted token: {}", token != null ? "Present" : "Null");

        if (token != null && jwtUtil.validateToken(token)) {
            String userId = jwtUtil.getUserIdFromToken(token);

            // 인증 객체 생성
            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // SecurityContext에 인증 정보 설정
            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.info("JWT authentication successful for user: {}", userId);
        } else {
            log.info("JWT authentication failed - token: {}, valid: {}",
                    token != null ? "present" : "null",
                    token != null && jwtUtil.validateToken(token));
        }

        filterChain.doFilter(request, response);
    }

    private boolean isOAuth2Path(String requestURI) {
        boolean isOAuth2 = requestURI.startsWith("/oauth2/") ||
                          requestURI.startsWith("/login/") ||
                          requestURI.startsWith("/api/oauth2/") ||
                          requestURI.startsWith("/api/login/");

        log.info("OAuth2 path check: URI={}, isOAuth2={}", requestURI, isOAuth2);
        return isOAuth2;
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}