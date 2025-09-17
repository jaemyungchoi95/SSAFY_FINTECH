package com.ssafy.fintech.gifthub.auth.handler;

import com.ssafy.fintech.gifthub.auth.service.CustomOAuth2User;
import com.ssafy.fintech.gifthub.auth.util.JwtUtil;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Slf4j(topic = "OAuth2SuccessHandler")
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                      HttpServletResponse response,
                                      Authentication authentication) throws IOException {
        
        CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();
        
        // 사용자 정보를 DB에 저장 (신규 가입 또는 기존 사용자 정보 업데이트)
        User user = userService.processOAuth2User(oAuth2User);
        
        // JWT 토큰 생성 (DB의 사용자 ID 사용)
        String accessToken = jwtUtil.generateAccessToken(user.getId().toString());

        log.info("OAuth2 로그인 성공 - DB ID: {}, 이메일: {}, 이름: {} 토큰: {}",
                user.getId(), user.getEmail(), user.getName(), accessToken);

        String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/login/success")
                .queryParam("accessToken", accessToken)
                .queryParam("userId", user.getId())
                .queryParam("userName", user.getName())
                .build()
                .encode()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}