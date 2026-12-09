package com.newtenco.blog.admin;

import com.newtenco.blog.core.security.LoginUser;
import com.newtenco.blog.core.util.Resp;
import com.newtenco.blog.user.UserRequest;
import com.newtenco.blog.user.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// /api/admin 아래 주소. ADMIN 역할 검사는 SecurityConfig의 주소 규칙이 이미 마쳤다
@RequiredArgsConstructor
@RestController
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/api/admin/hello")
    public ResponseEntity<Resp<String>> hello(@AuthenticationPrincipal LoginUser loginUser) {
        return Resp.ok("관리자 " + loginUser.username() + "님 환영합니다");
    }

    @DeleteMapping("/api/admin/boards/{id}")
    public ResponseEntity<Resp<Void>> deleteBoard(@PathVariable("id") Integer id) {
        adminService.관리자글삭제(id);
        return Resp.ok(null);
    }

    @PutMapping("/api/admin/users/{id}")
    public ResponseEntity<Resp<UserResponse.RolesDTO>> updateRoles(
            @PathVariable("id") Integer id,
            @Valid @RequestBody UserRequest.RolesDTO reqDTO) {
        return Resp.ok(adminService.역할수정(id, reqDTO));
    }
}