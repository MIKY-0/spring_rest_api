package com.newtenco.blog.board;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class BoardControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void 게시글_목록은_공통_응답_형식으로_내려온다() throws Exception {
        mvc.perform(get("/api/boards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.msg").value("성공"))
                .andExpect(jsonPath("$.body.length()").value(5))
                .andExpect(jsonPath("$.body[0].id").value(5))
                .andExpect(jsonPath("$.body[0].username").value("cos"));
    }

    @Test
    void 없는_경로는_공통_형식의_404로_내려온다() throws Exception {
        mvc.perform(get("/api/not-exists"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.msg").value("존재하지 않는 경로입니다"))
                .andExpect(jsonPath("$.body.code").value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.body.errors").isEmpty());
    }
}
