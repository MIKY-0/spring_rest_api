package com.newtenco.blog.core.errors;

import com.newtenco.blog.core.errors.ex.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.Resp;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void ErrorCode를_담은_예외는_그_상태코드와_메시지로_응답한다() {
        ResponseEntity<Resp<Resp.ErrorBody>> res = handler.handleApi(new ApiException(ErrorCode.BOARD_NOT_FOUND));

        assertEquals(404, res.getStatusCode().value());
        assertEquals(404, res.getBody().status());
        assertEquals("게시글을 찾을 수 없습니다", res.getBody().msg());
        assertEquals("BOARD_NOT_FOUND", res.getBody().body().code());
        assertTrue(res.getBody().body().errors().isEmpty());
    }

    @Test
    void 알수없는_예외는_내부_메시지를_숨기고_500으로_응답한다() {
        ResponseEntity<Resp<Resp.ErrorBody>> res = handler.handleUnknown(new IllegalStateException("내부 정보"));

        assertEquals(500, res.getStatusCode().value());
        assertEquals("INTERNAL_ERROR", res.getBody().body().code());
        assertEquals(ErrorCode.INTERNAL_ERROR.getMessage(), res.getBody().msg());
    }
}
