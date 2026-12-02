package com.newtenco.blog.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BoardApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("글 목록 0번 쪽은 최신 글 3개와 쪽 정보를 돌려준다")
    void list_firstPage() throws Exception {
        mockMvc.perform(get("/api/boards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.msg").value("성공"))
                .andExpect(jsonPath("$.body.boards.length()").value(3))
                .andExpect(jsonPath("$.body.boards[0].id").value(5))
                .andExpect(jsonPath("$.body.boards[1].id").value(4))
                .andExpect(jsonPath("$.body.boards[2].id").value(3))
                .andExpect(jsonPath("$.body.number").value(0))
                .andExpect(jsonPath("$.body.totalPage").value(2))
                .andExpect(jsonPath("$.body.isFirst").value(true))
                .andExpect(jsonPath("$.body.isLast").value(false));
    }

    @Test
    @DisplayName("글 목록 1번 쪽은 남은 글 2개를 돌려주고 마지막 쪽이다")
    void list_secondPage() throws Exception {
        mockMvc.perform(get("/api/boards").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.boards.length()").value(2))
                .andExpect(jsonPath("$.body.boards[0].id").value(2))
                .andExpect(jsonPath("$.body.boards[1].id").value(1))
                .andExpect(jsonPath("$.body.number").value(1))
                .andExpect(jsonPath("$.body.isLast").value(true));
    }

    @Test
    @DisplayName("글이 없는 쪽을 요청하면 빈 목록을 돌려준다")
    void list_emptyPage() throws Exception {
        mockMvc.perform(get("/api/boards").param("page", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.boards").isEmpty())
                .andExpect(jsonPath("$.body.totalPage").value(2));
    }

    @Test
    @DisplayName("음수 쪽 번호는 400 INVALID_INPUT이다")
    void list_negativePage() throws Exception {
        mockMvc.perform(get("/api/boards").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.body.errors").isEmpty());
    }

    @Test
    @DisplayName("숫자가 아닌 쪽 번호는 400 INVALID_INPUT이다")
    void list_pageNotNumber() throws Exception {
        mockMvc.perform(get("/api/boards").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }

    @Test
    @DisplayName("검색 결과의 전체 쪽 수는 검색 조건으로 센다")
    void search_countQuery() throws Exception {
        mockMvc.perform(get("/api/boards").param("keyword", "1").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.boards").isEmpty())
                .andExpect(jsonPath("$.body.totalPage").value(1));
    }

    @Test
    @DisplayName("한글 검색어로 검색한다")
    void search_korean() throws Exception {
        mockMvc.perform(get("/api/boards").param("keyword", "제목").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.boards.length()").value(2))
                .andExpect(jsonPath("$.body.boards[0].title").value("제목2"))
                .andExpect(jsonPath("$.body.boards[1].title").value("제목1"));
    }

    @Test
    @DisplayName("맞는 글이 없는 검색어는 빈 목록과 전체 쪽 수 0을 돌려준다")
    void search_noMatch() throws Exception {
        mockMvc.perform(get("/api/boards").param("keyword", "스프링"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.boards").isEmpty())
                .andExpect(jsonPath("$.body.totalPage").value(0))
                .andExpect(jsonPath("$.body.isFirst").value(true))
                .andExpect(jsonPath("$.body.isLast").value(true));
    }

    @Test
    @DisplayName("글 상세는 글과 작성자 정보를 돌려준다")
    void detail() throws Exception {
        mockMvc.perform(get("/api/boards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.id").value(1))
                .andExpect(jsonPath("$.body.title").value("제목1"))
                .andExpect(jsonPath("$.body.content").value("내용1"))
                .andExpect(jsonPath("$.body.userId").value(1))
                .andExpect(jsonPath("$.body.username").value("ssar"));
    }

    @Test
    @DisplayName("없는 글 번호는 404 BOARD_NOT_FOUND이다")
    void detail_notFound() throws Exception {
        mockMvc.perform(get("/api/boards/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.msg").value("게시글을 찾을 수 없습니다"))
                .andExpect(jsonPath("$.body.code").value("BOARD_NOT_FOUND"))
                .andExpect(jsonPath("$.body.errors").isEmpty());
    }

    @Test
    @DisplayName("숫자가 아닌 글 번호는 400 INVALID_INPUT이다")
    void detail_idNotNumber() throws Exception {
        mockMvc.perform(get("/api/boards/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }
}