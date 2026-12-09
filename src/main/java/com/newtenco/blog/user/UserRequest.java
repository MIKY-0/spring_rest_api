package com.newtenco.blog.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class UserRequest {

    public record JoinDTO(
            @NotBlank(message = "유저네임을 입력해주세요")
            @Size(min = 4, max = 20, message = "유저네임은 4~20자여야 합니다")
            String username,

            @NotBlank(message = "비밀번호를 입력해주세요")
            @Size(min = 4, max = 20, message = "비밀번호는 4~20자여야 합니다")
            String password,

            @NotBlank(message = "이메일을 입력해주세요")
            @Email(message = "이메일 형식이 올바르지 않습니다")
            @Size(max = 30, message = "이메일은 30자 이하여야 합니다")
            String email) {

        public User toEntity(String encPassword) {
            return User.builder()
                    .username(username)
                    .password(encPassword)
                    .email(email)
                    .build();
        }
    }

    public record LoginDTO(
            @NotBlank(message = "유저네임을 입력해주세요")
            String username,

            @NotBlank(message = "비밀번호를 입력해주세요")
            String password) {
    }

    // 내 정보 수정. 이메일은 꼭 받고, 비밀번호는 바꿀 때만 받는다
    public record UpdateDTO(
            @NotBlank(message = "이메일을 입력해주세요")
            @Email(message = "이메일 형식이 올바르지 않습니다")
            @Size(max = 30, message = "이메일은 30자 이하여야 합니다")
            String email,

            @Size(min = 4, max = 20, message = "비밀번호는 4~20자여야 합니다")
            String password) {

        // 비밀번호 칸을 비워 보낸 값("", 공백)은 "바꾸지 않음"이므로 null로 바꿔 둔다
        public UpdateDTO {
            if (password != null && password.isBlank()) {
                password = null;
            }
        }

        public boolean isPasswordChange() {
            return password != null;
        }
    }

    // 관리자가 회원의 역할을 통째로 바꾼다. Role에 없는 이름은 JSON을 읽는 단계에서 거절된다
    public record RolesDTO(
            @NotEmpty(message = "역할을 하나 이상 골라주세요")
            Set<Role> roles) {
    }
}