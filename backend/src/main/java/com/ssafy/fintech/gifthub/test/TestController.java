package com.ssafy.fintech.gifthub.test;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/jwt")
    public ResponseEntity<?> testJwtAuth(@UserId Long userId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        log.info("JWT Test - UserId: {}, Auth: {}, Principal: {}", 
                userId, auth != null ? auth.getName() : "null", 
                auth != null ? auth.getPrincipal() : "null");
        
        return ResponseEntity.ok(Map.of(
                "message", "JWT Authentication Success",
                "userId", userId,
                "principal", auth != null ? auth.getPrincipal() : "null",
                "authenticated", auth != null ? auth.isAuthenticated() : false
        ));
    }

    @GetMapping("/public")
    public ResponseEntity<?> testPublic() {
        log.info("Public endpoint accessed");
        return ResponseEntity.ok(Map.of("message", "Public endpoint - no auth required"));
    }
}