package com.newtenco.blog.auth;

public class AuthResponse {

    // 재발급 결과. Controller가 두 토큰을 응답 헤더로 보낸다
    public record TokenDTO(String accessToken, String refreshToken) {
    }
}