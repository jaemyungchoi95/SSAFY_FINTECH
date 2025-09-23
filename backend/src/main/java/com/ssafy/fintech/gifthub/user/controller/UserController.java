package com.ssafy.fintech.gifthub.user.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.user.service.UserDetailResponseDto;
import com.ssafy.fintech.gifthub.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "사용자 관리 API")
public class UserController {

    private final UserService userService;

    @Operation(summary = "내 정보 조회", description = "로그인된 사용자의 상세 정보를 조회합니다.")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDetailResponseDto>> getMe(
            @Parameter(hidden = true) @UserId Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(
                userService.getMe(userId)
        ));
    }

    // 로그아웃
//    @PostMapping("/logout")
//    public ResponseEntity<ApiResponse<UserDetailResponseDto>> logout()

    @Operation(summary = "회원 탈퇴", description = "로그인된 사용자의 계정을 삭제합니다.")
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<?>> deleteMe(
            @Parameter(hidden = true) @UserId Long userId) {
        userService.deleteMe(userId);
        return ResponseEntity.ok(ApiResponse.accepted());
    }
}
