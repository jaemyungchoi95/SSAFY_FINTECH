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
import org.springframework.web.bind.annotation.*;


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

    @Operation(summary = "로그아웃", description = "사용자 로그아웃을 처리하고 토큰을 블랙리스트에 추가합니다.")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorizationHeader) {

        // "Bearer " 접두사 제거
        String token = authorizationHeader.substring(7);
        userService.logout(token);
        return ResponseEntity.ok(ApiResponse.ok("로그아웃이 완료되었습니다."));
    }

    @Operation(summary = "회원 탈퇴", description = "로그인된 사용자의 계정을 삭제합니다.")
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<?>> deleteMe(
            @Parameter(hidden = true) @UserId Long userId) {
        userService.deleteMe(userId);
        return ResponseEntity.ok(ApiResponse.accepted());
    }
}
