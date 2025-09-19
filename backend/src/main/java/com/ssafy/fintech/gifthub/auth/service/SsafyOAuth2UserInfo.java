package com.ssafy.fintech.gifthub.auth.service;

import java.util.Map;

public class SsafyOAuth2UserInfo extends OAuth2UserInfo {

    public SsafyOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getName() {
        return (String) attributes.get("name");
    }

    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }
}