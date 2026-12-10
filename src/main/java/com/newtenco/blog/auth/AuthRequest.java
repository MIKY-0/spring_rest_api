package com.newtenco.blog.auth;

import jakarta.validation.constraints.NotBlank;

public class AuthRequest {

    // 재발급과 로그아웃이 함께 쓰는 요청 본문
    public record RefreshDTO(
            @NotBlank(message = "리프레시 토큰이 필요합니다")
            String refreshToken) {
    }
}