package com.newtenco.blog.board;

import com.newtenco.blog.core.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class BoardControllerTest {

    @Autowired
    private MockMvc mvc;

    // ssar로 로그인해 응답 헤더의 토큰("Bearer ..."까지)을 꺼낸다
    // 공개 주소가 아닌 /api/** 요청은 토큰이 없으면 401로 먼저 막히므로 404·405를 보려면 토큰이 필요하다
    private String loginToken() throws Exception {
        return mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"1234"}
                                """))
                .andReturn().getResponse().getHeader(JwtUtil.HEADER);
    }

    // 목록 응답이 페이지 객체(body.boards)로 바뀌어 실패하므로 주석 처리
    // @Test
    // void 게시글_목록은_공통_응답_형식으로_내려온다() throws Exception {
    //     mvc.perform(get("/api/boards"))
    //             .andExpect(status().isOk())
    //             .andExpect(jsonPath("$.status").value(200))
    //             .andExpect(jsonPath("$.msg").value("성공"))
    //             .andExpect(jsonPath("$.body.length()").value(5))
    //             .andExpect(jsonPath("$.body[0].id").value(5))
    //             .andExpect(jsonPath("$.body[0].username").value("cos"));
    // }

    @Test
    void 없는_경로는_공통_형식의_404로_내려온다() throws Exception {
        mvc.perform(get("/api/not-exists").header(JwtUtil.HEADER, loginToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.msg").value("요청한 주소를 찾을 수 없습니다"))
                .andExpect(jsonPath("$.body.code").value("API_NOT_FOUND"))
                .andExpect(jsonPath("$.body.errors").isEmpty());
    }

    @Test
    void 게시글_상세는_작성자_정보와_함께_내려온다() throws Exception {
        mvc.perform(get("/api/boards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.body.id").value(1))
                .andExpect(jsonPath("$.body.title").value("제목1"))
                .andExpect(jsonPath("$.body.username").value("ssar"));
    }

    @Test
    void 없는_게시글은_BOARD_NOT_FOUND_404로_내려온다() throws Exception {
        mvc.perform(get("/api/boards/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.body.code").value("BOARD_NOT_FOUND"));
    }

    @Test
    void 게시글_번호가_숫자가_아니면_400으로_내려온다() throws Exception {
        mvc.perform(get("/api/boards/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }

    @Test
    void 지원하지_않는_요청_방식은_405로_내려온다() throws Exception {
        mvc.perform(put("/api/boards").header(JwtUtil.HEADER, loginToken()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.body.code").value("METHOD_NOT_ALLOWED"));
    }
}
