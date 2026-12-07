package com.newtenco.blog.core.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CorsIntegrationTest {

    // 허락한 화면의 출처와 허락하지 않은 출처다
    private static final String FRONT = "http://localhost:5173";
    private static final String OTHER = "http://localhost:4000";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("허용한 출처의 사전 요청은 토큰이 없어도 200이고 허용 헤더가 붙는다")
    void preflight_allowedOrigin() throws Exception {
        mockMvc.perform(options("/api/users/me")
                        .header(HttpHeaders.ORIGIN, FRONT)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONT))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET,POST,PUT,DELETE"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "authorization"));
    }

    @Test
    @DisplayName("허용하지 않은 출처의 사전 요청은 403 CORS_REJECTED이다")
    void preflight_otherOrigin() throws Exception {
        mockMvc.perform(options("/api/users/me")
                        .header(HttpHeaders.ORIGIN, OTHER)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.msg").value("허용되지 않은 출처의 요청입니다"))
                .andExpect(jsonPath("$.body.code").value("CORS_REJECTED"))
                .andExpect(jsonPath("$.body.errors").isEmpty());
    }

    @Test
    @DisplayName("허용하지 않은 메서드의 사전 요청도 403 CORS_REJECTED이다")
    void preflight_notAllowedMethod() throws Exception {
        mockMvc.perform(options("/api/boards/1")
                        .header(HttpHeaders.ORIGIN, FRONT)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.body.code").value("CORS_REJECTED"));
    }

    @Test
    @DisplayName("로그인 응답의 Authorization 헤더를 화면이 읽을 수 있게 노출한다")
    void login_exposesAuthorization() throws Exception {
        mockMvc.perform(post("/login")
                        .header(HttpHeaders.ORIGIN, FRONT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONT))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization"))
                .andExpect(header().exists(HttpHeaders.AUTHORIZATION));
    }

    @Test
    @DisplayName("허용한 출처에서 온 요청이 401이어도 허용 헤더가 붙어 화면이 본문을 읽을 수 있다")
    void unauthorized_hasAllowOrigin() throws Exception {
        mockMvc.perform(get("/api/users/me").header(HttpHeaders.ORIGIN, FRONT))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONT))
                .andExpect(jsonPath("$.body.code").value("LOGIN_REQUIRED"));
    }
}