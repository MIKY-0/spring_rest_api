package com.newtenco.blog.core.security;

import com.newtenco.blog.user.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

// 토큰으로 확인한 로그인 회원이다
// JwtAuthenticationFilter가 SecurityContextHolder에 넣고, Controller가 @AuthenticationPrincipal로 꺼낸다
public record LoginUser(Integer id, String username, List<Role> roles) {

    // Spring Security가 읽는 권한 목록. hasRole("ADMIN")은 권한 ROLE_ADMIN을 찾으므로 역할 이름 앞에 ROLE_를 붙인다
    public List<SimpleGrantedAuthority> authorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .toList();
    }
}