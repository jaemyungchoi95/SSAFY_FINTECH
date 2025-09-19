package com.ssafy.fintech.gifthub.user.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.user.service.UserDetailResponseDto;
import com.ssafy.fintech.gifthub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDetailResponseDto>> getMe(@UserId Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(
                userService.getMe(userId)
        ));
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<?>> deleteMe(@UserId Long userId) {
        userService.deleteMe(userId);
        return ResponseEntity.ok(ApiResponse.accepted());
    }
}
