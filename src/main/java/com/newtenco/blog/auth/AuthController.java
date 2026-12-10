package com.newtenco.blog.auth;

import com.newtenco.blog.core.util.JwtUtil;
import com.newtenco.blog.core.util.Resp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// 리프레시 토큰을 받는 주소. 액세스 토큰이 만료된 뒤에 부르므로 로그인 없이 열려 있다
@RequiredArgsConstructor
@RestController
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    @PostMapping("/reissue")
    public ResponseEntity<Resp<Void>> reissue(@Valid @RequestBody AuthRequest.RefreshDTO reqDTO) {
        AuthResponse.TokenDTO tokenDTO = refreshTokenService.재발급(reqDTO.refreshToken());
        HttpHeaders headers = new HttpHeaders();
        headers.set(JwtUtil.HEADER, tokenDTO.accessToken());
        headers.set(RefreshTokenService.HEADER, tokenDTO.refreshToken());
        return Resp.ok(null, headers);
    }

    @PostMapping("/logout")
    public ResponseEntity<Resp<Void>> logout(@Valid @RequestBody AuthRequest.RefreshDTO reqDTO) {
        refreshTokenService.폐기(reqDTO.refreshToken());
        return Resp.ok(null);
    }
}