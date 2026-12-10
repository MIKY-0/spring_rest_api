package com.newtenco.blog.user;

import com.newtenco.blog.auth.RefreshTokenService;
import com.newtenco.blog.core.security.LoginUser;
import com.newtenco.blog.core.util.JwtUtil;
import com.newtenco.blog.core.util.Resp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class UserController {

    private final UserService userService;

    @PostMapping("/join")
    public ResponseEntity<Resp<UserResponse.JoinDTO>> join(@Valid @RequestBody UserRequest.JoinDTO reqDTO) {
        return Resp.ok(userService.회원가입(reqDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<Resp<UserResponse.UserDTO>> login(@Valid @RequestBody UserRequest.LoginDTO reqDTO) {
        UserResponse.LoginDTO loginDTO = userService.로그인(reqDTO);
        HttpHeaders headers = new HttpHeaders();
        headers.set(JwtUtil.HEADER, loginDTO.accessToken());
        headers.set(RefreshTokenService.HEADER, loginDTO.refreshToken());
        return Resp.ok(loginDTO.user(), headers);
    }

    // 누구의 정보인지는 주소가 아니라 토큰으로 정한다
    @GetMapping("/api/users/me")
    public ResponseEntity<Resp<UserResponse.UserDTO>> me(@AuthenticationPrincipal LoginUser loginUser) {
        return Resp.ok(userService.내정보(loginUser.id()));
    }

    // 고칠 회원도 주소나 본문이 아니라 토큰으로 정한다
    @PutMapping("/api/users/me")
    public ResponseEntity<Resp<UserResponse.UserDTO>> update(
            @AuthenticationPrincipal LoginUser loginUser,
            @Valid @RequestBody UserRequest.UpdateDTO reqDTO) {
        return Resp.ok(userService.내정보수정(reqDTO, loginUser.id()));
    }

    @GetMapping("/check-username")
    public ResponseEntity<Resp<UserResponse.AvailableDTO>> checkUsername(@RequestParam("username") String username) {
        return Resp.ok(userService.유저네임중복체크(username));
    }
}