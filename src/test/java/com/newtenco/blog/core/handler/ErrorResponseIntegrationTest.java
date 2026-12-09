package com.newtenco.blog.core.handler;

import com.newtenco.blog.core.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorResponseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // ssar로 로그인해 응답 헤더의 토큰("Bearer ..."까지)을 꺼낸다
    private String loginToken() throws Exception {
        return mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"1234"}
                                """))
                .andReturn().getResponse().getHeader(JwtUtil.HEADER);
    }

    @Test
    @DisplayName("로그인한 회원이 없는 주소를 부르면 404 API_NOT_FOUND이다")
    void apiNotFound() throws Exception {
        mockMvc.perform(get("/api/hello").header(JwtUtil.HEADER, loginToken()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.msg").value("요청한 주소를 찾을 수 없습니다"))
                .andExpect(jsonPath("$.body.code").value("API_NOT_FOUND"))
                .andExpect(jsonPath("$.body.errors").isEmpty());
    }

    @Test
    @DisplayName("로그인한 회원이 지원하지 않는 메서드를 부르면 405 METHOD_NOT_ALLOWED이고 Allow 헤더가 붙는다")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(put("/api/boards").header(JwtUtil.HEADER, loginToken()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET, POST"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.msg").value("지원하지 않는 요청 방식입니다"))
                .andExpect(jsonPath("$.body.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    @DisplayName("JSON이 아닌 본문은 415 MEDIA_TYPE_NOT_SUPPORTED이다")
    void mediaTypeNotSupported() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("love"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.body.code").value("MEDIA_TYPE_NOT_SUPPORTED"));
    }

    @Test
    @DisplayName("문법이 깨진 JSON 본문은 400 INVALID_INPUT이다")
    void brokenJson() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"love\","))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }

    @Test
    @DisplayName("꼭 필요한 요청 파라미터가 빠지면 400 INVALID_INPUT이다")
    void missingParameter() throws Exception {
        mockMvc.perform(get("/check-username"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }
}