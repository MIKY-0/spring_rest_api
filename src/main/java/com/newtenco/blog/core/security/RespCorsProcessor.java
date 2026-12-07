package com.newtenco.blog.core.security;

import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.Resp;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.DefaultCorsProcessor;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

// CORS 규칙 검사는 부모 클래스 DefaultCorsProcessor가 하던 대로 둔다
// 거절할 때 쓰는 응답만 Resp 모양으로 바꾼다
@RequiredArgsConstructor
@Component
public class RespCorsProcessor extends DefaultCorsProcessor {

    private final JsonMapper jsonMapper;

    // 허락하지 않은 출처·메서드·헤더의 요청을 거절할 때 불리는 메서드다
    // 부모 클래스는 여기서 403과 "Invalid CORS request"를 쓴다
    @Override
    protected void rejectRequest(ServerHttpResponse response) throws IOException {
        ErrorCode errorCode = ErrorCode.CORS_REJECTED;
        response.setStatusCode(errorCode.getStatus());
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        jsonMapper.writeValue(response.getBody(), Resp.failBody(errorCode));
        response.flush();
    }
}