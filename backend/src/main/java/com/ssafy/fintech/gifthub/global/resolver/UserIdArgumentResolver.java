package com.ssafy.fintech.gifthub.global.resolver;

import com.ssafy.fintech.gifthub.auth.util.JwtUtil;
import com.ssafy.fintech.gifthub.global.annotation.UserId;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserIdArgumentResolver implements HandlerMethodArgumentResolver {

    private final JwtUtil jwtUtil;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(UserId.class) && 
               (parameter.getParameterType().equals(Long.class) || 
                parameter.getParameterType().equals(String.class));
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {

        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        String authHeader = request.getHeader("Authorization");

        UserId userIdAnnotation = parameter.getParameterAnnotation(UserId.class);
        boolean isRequired = userIdAnnotation.required();

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (isRequired) {
                throw new IllegalArgumentException("JWT 토큰이 없습니다.");
            }
            return null;
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.validateToken(token)) {
            throw new IllegalArgumentException("유효하지 않은 JWT 토큰입니다.");
        }

        String userId = jwtUtil.getUserIdFromToken(token);

        if (parameter.getParameterType().equals(Long.class)) {
            return Long.parseLong(userId);
        }

        return userId;
    }
}