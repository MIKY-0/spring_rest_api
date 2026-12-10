package com.newtenco.blog.core.security;

import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.Resp;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

// 필터 단계에서 막힌 요청에 Resp 모양으로 응답한다
@RequiredArgsConstructor
@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    // 객체를 JSON으로 바꾸는 객체다. Controller의 응답을 JSON으로 바꿀 때 쓰는 것과 같다
    private final JsonMapper jsonMapper;

    // 인증 정보가 없는 요청이 막혔다. 만료된 토큰이면 재발급을 받을 수 있게 코드를 나눈다
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        if (request.getAttribute(JwtAuthenticationFilter.TOKEN_EXPIRED) != null) {
            write(response, ErrorCode.ACCESS_TOKEN_EXPIRED);
        } else {
            write(response, ErrorCode.LOGIN_REQUIRED);
        }
    }

    // 누구인지는 알지만 이 주소가 허락되지 않았을 때 불린다
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        write(response, ErrorCode.ACCESS_DENIED);
    }

    private void write(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(), Resp.failBody(errorCode));
    }
}