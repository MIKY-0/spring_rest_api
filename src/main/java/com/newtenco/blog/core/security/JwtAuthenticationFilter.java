package com.newtenco.blog.core.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.newtenco.blog.core.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// 요청의 Authorization 헤더에서 토큰을 읽어, 이 요청을 보낸 회원을 SecurityContextHolder에 알린다
// 요청을 막지는 않는다. 막을지는 SecurityConfig의 주소 규칙이 정한다
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(JwtUtil.HEADER);
        if (header != null && header.startsWith(JwtUtil.TOKEN_PREFIX)) {
            try {
                LoginUser loginUser = jwtUtil.verify(header.substring(JwtUtil.TOKEN_PREFIX.length()));
                // 인증을 마친 Authentication을 만든다
                // 인자는 차례로 principal(누구인지), credentials(비밀번호 자리), authorities(권한 목록)이다
                // 토큰으로 이미 확인했으므로 비밀번호 자리는 null이고, 권한은 아직 없어 빈 목록이다
                Authentication authentication =
                        UsernamePasswordAuthenticationToken.authenticated(loginUser, null, List.of());
                // 만든 인증 정보를 SecurityContextHolder에 넣는다. 뒤의 주소 규칙과 Controller가 여기에서 꺼낸다
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JWTVerificationException e) {
                // 위조·만료·형식 오류 토큰은 인증 정보를 넣지 않고 넘긴다. 익명 요청으로 처리된다
            }
        }
        filterChain.doFilter(request, response);
    }
}