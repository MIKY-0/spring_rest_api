package com.newtenco.blog.core.handler;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 아직 실제 API가 없는 경우(입력값 검증, 요청 본문, 필수 파라미터)를 테스트 전용 컨트롤러로 확인한다
class GlobalExceptionHandlerTest {

    record SaveDTO(@NotBlank(message = "제목을 입력해주세요") String title) {
    }

    @RestController
    static class TestController {

        @PostMapping("/test/save")
        public String save(@Valid @RequestBody SaveDTO dto) {
            return "ok";
        }

        @GetMapping("/test/param")
        public String param(@RequestParam("name") String name) {
            return name;
        }

        @GetMapping("/test/error")
        public String error() {
            throw new IllegalStateException("내부 정보");
        }
    }

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new TestController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void 입력값_검증_실패는_400과_필드별_errors로_내려온다() throws Exception {
        mvc.perform(post("/test/save").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.body.errors[0].field").value("title"))
                .andExpect(jsonPath("$.body.errors[0].message").value("제목을 입력해주세요"));
    }

    @Test
    void 깨진_JSON_본문은_400으로_내려온다() throws Exception {
        mvc.perform(post("/test/save").contentType(MediaType.APPLICATION_JSON).content("{\"title\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }

    @Test
    void 필수_파라미터가_없으면_400으로_내려온다() throws Exception {
        mvc.perform(get("/test/param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }

    @Test
    void 처리하지_못한_예외는_내부_메시지를_숨기고_500으로_내려온다() throws Exception {
        mvc.perform(get("/test/error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.body.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.msg").value("서버에 문제가 생겼습니다. 관리자에게 문의하세요"));
    }
}
