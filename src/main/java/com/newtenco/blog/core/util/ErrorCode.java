package com.newtenco.blog.core.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값을 확인해주세요"),
    API_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 주소를 찾을 수 없습니다"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식입니다"),
    MEDIA_TYPE_NOT_SUPPORTED(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 본문 형식입니다"),
    USERNAME_DUPLICATE(HttpStatus.BAD_REQUEST, "이미 사용 중인 유저네임입니다"),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "유저네임 또는 비밀번호가 일치하지 않습니다"),
    LOGIN_REQUIRED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다"),
    ACCESS_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "로그인 시간이 만료되었습니다"),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "다시 로그인해주세요"),
    CORS_REJECTED(HttpStatus.FORBIDDEN, "허용되지 않은 출처의 요청입니다"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다"),
    BOARD_NOT_FOUND(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다"),
    BOARD_FORBIDDEN(HttpStatus.FORBIDDEN, "게시글 작성자만 수정하거나 삭제할 수 있습니다"),
    REPLY_NOT_FOUND(HttpStatus.NOT_FOUND, "댓글을 찾을 수 없습니다"),
    REPLY_FORBIDDEN(HttpStatus.FORBIDDEN, "댓글 작성자만 삭제할 수 있습니다"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버에 문제가 생겼습니다. 관리자에게 문의하세요");

    private final HttpStatus status;
    private final String message;
}