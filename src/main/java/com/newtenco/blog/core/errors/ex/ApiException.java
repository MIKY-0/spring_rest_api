package com.newtenco.blog.core.errors.ex;

import com.newtenco.blog.core.util.ErrorCode;
import lombok.Getter;

// 서비스·컨트롤러에서 ErrorCode 하나만 담아 던지면 전역 예외 처리기가 공통 응답으로 바꾼다
@Getter
public class ApiException extends RuntimeException {

    private final ErrorCode errorCode;

    public ApiException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
