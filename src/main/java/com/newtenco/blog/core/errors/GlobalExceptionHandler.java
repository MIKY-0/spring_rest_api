package com.newtenco.blog.core.errors;

import com.newtenco.blog.core.errors.ex.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.Resp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

// 컨트롤러 밖으로 나온 예외를 모두 공통 응답 형식으로 바꿔 내려준다
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 우리가 직접 던진 예외: 담긴 ErrorCode 그대로 응답
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> handleApi(ApiException e) {
        return Resp.fail(e.getErrorCode());
    }

    // 요청 DTO 입력값 검증 실패: 틀린 필드와 이유를 errors 목록에 담는다
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> handleInvalid(MethodArgumentNotValidException e) {
        List<Resp.FieldErrorDTO> errors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new Resp.FieldErrorDTO(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return Resp.fail(ErrorCode.INVALID_INPUT, errors);
    }

    // 존재하지 않는 URL 요청
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> handleNoResource(NoResourceFoundException e) {
        return Resp.fail(ErrorCode.RESOURCE_NOT_FOUND);
    }

    // 처리하지 못한 예외: 내부 정보는 로그에만 남기고 500으로 응답
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> handleUnknown(Exception e) {
        log.error("처리되지 않은 예외", e);
        return Resp.fail(ErrorCode.INTERNAL_ERROR);
    }
}
