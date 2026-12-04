package com.newtenco.blog.core.security;

// 토큰으로 확인한 로그인 회원이다
// JwtAuthenticationFilter가 SecurityContextHolder에 넣고, Controller가 @AuthenticationPrincipal로 꺼낸다
public record LoginUser(Integer id, String username) {
}