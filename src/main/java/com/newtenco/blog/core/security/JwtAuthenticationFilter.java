package com.newtenco.blog.core.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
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

// 요청의 Authorization 헤더에서 토큰을 읽어, 이 요청을 보낸 회원을 SecurityContextHolder에 알린다
// 요청을 막지는 않는다. 막을지는 SecurityConfig의 주소 규칙이 정한다
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // 서명은 맞지만 만료된 토큰이었다는 표시. 401 응답을 쓰는 SecurityErrorHandler가 읽는다
    public static final String TOKEN_EXPIRED = "tokenExpired";

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(JwtUtil.HEADER);
        if (header != null && header.startsWith(JwtUtil.TOKEN_PREFIX)) {
            try {
                LoginUser loginUser = jwtUtil.verify(header.substring(JwtUtil.TOKEN_PREFIX.length()));
                // 인증을 마친 Authentication을 만든다. 차례로 principal(누구인지), credentials(비밀번호 자리), authorities(권한 목록)
                // 토큰으로 이미 확인했으므로 비밀번호 자리는 null이고, 권한은 토큰의 역할로 만든 목록이다
                Authentication authentication =
                        UsernamePasswordAuthenticationToken.authenticated(loginUser, null, loginUser.authorities());
                // 만든 인증 정보를 SecurityContextHolder에 넣는다. 뒤의 주소 규칙과 Controller가 여기에서 꺼낸다
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (TokenExpiredException e) {
                // 만료된 토큰도 익명으로 넘기되, 만료였다는 표시를 요청에 남긴다
                request.setAttribute(TOKEN_EXPIRED, true);
            } catch (JWTVerificationException e) {
                // 위조·형식 오류 토큰은 인증 정보를 넣지 않고 넘긴다. 익명 요청으로 처리된다
            }
        }
        filterChain.doFilter(request, response);
    }
}