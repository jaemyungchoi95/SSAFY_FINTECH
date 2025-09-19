package com.ssafy.fintech.gifthub.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j(topic = "CustomOAuth2UserService")
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String userNameAttributeName = userRequest.getClientRegistration()
                .getProviderDetails()
                .getUserInfoEndpoint()
                .getUserNameAttributeName();

        Map<String, Object> attributes = oAuth2User.getAttributes();
        
        log.info("OAuth2 사용자 정보 - registrationId: {}", registrationId);
        log.info("OAuth2 전체 attributes: {}", attributes);
        log.info("OAuth2 개별 필드 - userId: {}, email: {}, name: {}", 
                attributes.get("userId"), attributes.get("email"), attributes.get("name"));

        OAuth2UserInfo userInfo = getOAuth2UserInfo(registrationId, attributes);
        
        return new CustomOAuth2User(
            oAuth2User.getAuthorities(),
            attributes,
            userNameAttributeName,
            userInfo
        );
    }

    private OAuth2UserInfo getOAuth2UserInfo(String registrationId, Map<String, Object> attributes) {
        if ("ssafy".equals(registrationId)) {
            return new SsafyOAuth2UserInfo(attributes);
        }
        throw new OAuth2AuthenticationException("지원하지 않는 OAuth2 제공자입니다: " + registrationId);
    }
}