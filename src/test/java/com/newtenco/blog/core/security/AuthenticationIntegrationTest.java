package com.newtenco.blog.core.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.newtenco.blog.core.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // 서버와 같은 서명 키다. 만료된 토큰과 없는 회원의 토큰을 직접 만들 때 쓴다
    @Value("${app.jwt.secret}")
    private String secret;

    private String loginToken() throws Exception {
        return mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"1234"}
                                """))
                .andReturn().getResponse().getHeader(JwtUtil.HEADER);
    }

    private String token(String key, int id, String username, Instant expiresAt) {
        return JwtUtil.TOKEN_PREFIX + JWT.create()
                .withSubject(username)
                .withClaim("id", id)
                .withClaim("username", username)
                .withExpiresAt(expiresAt)
                .sign(Algorithm.HMAC512(key));
    }

    @Test
    @DisplayName("토큰을 보내면 내 정보를 돌려준다")
    void me() throws Exception {
        mockMvc.perform(get("/api/users/me").header(JwtUtil.HEADER, loginToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.id").value(1))
                .andExpect(jsonPath("$.body.username").value("ssar"))
                .andExpect(jsonPath("$.body.email").value("ssar@metacoding.com"));
    }

    @Test
    @DisplayName("토큰 없이 잠긴 주소를 부르면 401 LOGIN_REQUIRED이고 세션을 만들지 않는다")
    void me_noToken() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.msg").value("로그인이 필요합니다"))
                .andExpect(jsonPath("$.body.code").value("LOGIN_REQUIRED"))
                .andExpect(jsonPath("$.body.errors").isEmpty())
                .andReturn();
        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("다른 키로 서명한 토큰은 401 LOGIN_REQUIRED이다")
    void me_otherKeyToken() throws Exception {
        String forged = token("other-secret-key-other-secret-key-other-secret-key-other-secret-key",
                1, "ssar", Instant.now().plus(Duration.ofMinutes(30)));
        mockMvc.perform(get("/api/users/me").header(JwtUtil.HEADER, forged))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.body.code").value("LOGIN_REQUIRED"));
    }

    @Test
    @DisplayName("만료된 토큰은 401 LOGIN_REQUIRED이다")
    void me_expiredToken() throws Exception {
        String expired = token(secret, 1, "ssar", Instant.now().minus(Duration.ofMinutes(1)));
        mockMvc.perform(get("/api/users/me").header(JwtUtil.HEADER, expired))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.body.code").value("LOGIN_REQUIRED"));
    }

    @Test
    @DisplayName("만료된 토큰을 보내도 누구나 쓰는 글 목록은 볼 수 있다")
    void boards_expiredToken() throws Exception {
        String expired = token(secret, 1, "ssar", Instant.now().minus(Duration.ofMinutes(1)));
        mockMvc.perform(get("/api/boards").header(JwtUtil.HEADER, expired))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.boards.length()").value(3));
    }

    @Test
    @DisplayName("토큰은 올바르지만 회원이 없으면 404 USER_NOT_FOUND이다")
    void me_unknownUser() throws Exception {
        String ghost = token(secret, 999, "ghost", Instant.now().plus(Duration.ofMinutes(30)));
        mockMvc.perform(get("/api/users/me").header(JwtUtil.HEADER, ghost))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.body.code").value("USER_NOT_FOUND"));
    }

    @Test
    @DisplayName("규칙에 없는 주소는 로그인한 회원에게 403 ACCESS_DENIED이다")
    void unknownPath_withToken() throws Exception {
        mockMvc.perform(get("/hello").header(JwtUtil.HEADER, loginToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.msg").value("접근 권한이 없습니다"))
                .andExpect(jsonPath("$.body.code").value("ACCESS_DENIED"));
    }

    @Test
    @DisplayName("규칙에 없는 주소도 토큰이 없으면 먼저 401 LOGIN_REQUIRED이다")
    void unknownPath_noToken() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.body.code").value("LOGIN_REQUIRED"));
    }
}