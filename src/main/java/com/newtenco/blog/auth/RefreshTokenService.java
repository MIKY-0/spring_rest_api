package com.newtenco.blog.auth;

import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.JwtUtil;
import com.newtenco.blog.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Transactional(readOnly = true)
@Service
public class RefreshTokenService {

    // 리프레시 토큰을 담는 응답 헤더 이름
    public static final String HEADER = "Refresh-Token";

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;
    private final Duration refreshTokenExpiration;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtUtil jwtUtil,
                               @Value("${app.jwt.refresh-token-expiration}") Duration refreshTokenExpiration) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtUtil = jwtUtil;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    // 짐작할 수 없는 무작위 문자열을 만들어 주인·만료 시각과 함께 저장한다
    @Transactional
    public String 발급(User user) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().plus(refreshTokenExpiration))
                .build();
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    @Transactional
    public AuthResponse.TokenDTO 재발급(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenJoinUser(token)
                .orElseThrow(() -> new ApiException(ErrorCode.REFRESH_TOKEN_INVALID));
        // 행은 만료되어도 남아 있으므로, 찾았더라도 14일이 지난 토큰이면 거절한다
        if (refreshToken.isExpired()) {
            throw new ApiException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        // 교체(rotation): 한 번 쓴 리프레시 토큰은 지우고 새 토큰을 준다
        refreshTokenRepository.delete(refreshToken);
        User user = refreshToken.getUser();
        // 새 액세스 토큰의 역할은 옛 토큰이 아니라 데이터베이스에서 다시 읽는다
        // 발급()이 새 리프레시 토큰을 만들어 데이터베이스에 저장하고 그 문자열을 돌려준다
        return new AuthResponse.TokenDTO(jwtUtil.create(user), 발급(user));
    }

    // 로그아웃. 없는 토큰이어도 결과(그 토큰을 쓸 수 없음)가 같으므로 성공으로 끝낸다
    @Transactional
    public void 폐기(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(refreshTokenRepository::delete);
    }

    // 비밀번호를 바꾸면 모든 기기의 리프레시 토큰을 지운다
    @Transactional
    public void 모두폐기(Integer userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }
}