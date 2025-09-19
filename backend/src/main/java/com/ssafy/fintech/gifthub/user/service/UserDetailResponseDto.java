package com.ssafy.fintech.gifthub.user.service;

import com.ssafy.fintech.gifthub.user.entity.User;

import java.time.LocalDateTime;

public record UserDetailResponseDto(
        Long userId,
        String name,
        String email,
        int balance,
        LocalDateTime createdAt
) {
    public static UserDetailResponseDto of(User user) {
        return new UserDetailResponseDto(user.getId(), user.getName(), user.getEmail(), user.getBalance(), user.getCreatedAt());
    }
}
