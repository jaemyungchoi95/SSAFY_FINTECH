package com.ssafy.fintech.gifthub.user.service;

import com.ssafy.fintech.gifthub.auth.service.CustomOAuth2User;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j(topic = "UserServiceImpl")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public User processOAuth2User(CustomOAuth2User oAuth2User) {
        String email = oAuth2User.getEmail();
        String name  = oAuth2User.getUserName();

        return userRepository.findByEmail(email)
                .map(existingUser -> {
                    log.info("기존 사용자 로그인: {}", email);
                    existingUser.updateProfile(name, email);
                    return existingUser; // 영속 상태 변경이라 save 생략 가능(JPA flush 시 반영)
                })
                .orElseGet(() -> {
                    log.info("신규 사용자 회원가입: {}", email);
                    User newUser = User.createForSso(email, name); // ← 팩토리 사용
                    return userRepository.save(newUser);
                });
    }

    @Override
    public UserDetailResponseDto getMe(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> CustomException.of(ErrorCode.USER_NOT_FOUND)
        );

        if (user.getDeletedAt() != null) {
            throw CustomException.of(ErrorCode.USER_DELETED);
        }

        return UserDetailResponseDto.of(user);
    }

    @Override
    public void deleteMe(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> CustomException.of(ErrorCode.USER_NOT_FOUND)
        );

        if (user.getDeletedAt() != null) {
            throw CustomException.of(ErrorCode.USER_DELETED);
        }

        userRepository.delete(user);
    }
}