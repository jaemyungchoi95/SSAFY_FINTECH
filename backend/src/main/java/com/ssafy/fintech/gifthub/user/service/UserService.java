package com.ssafy.fintech.gifthub.user.service;

import com.ssafy.fintech.gifthub.auth.service.CustomOAuth2User;
import com.ssafy.fintech.gifthub.user.entity.User;

public interface UserService {

    User processOAuth2User(CustomOAuth2User oAuth2User);

    UserDetailResponseDto getMe(Long userId);

    void deleteMe(Long userId);

    void logout(String token);
}
