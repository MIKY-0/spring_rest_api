package com.newtenco.blog.auth;

import com.newtenco.blog.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@NoArgsConstructor
@Getter
@Entity
@Table(name = "refresh_token_tb")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 클라이언트에게 준 토큰 문자열(UUID 36자). 이 값 하나로 행을 찾으므로 겹치면 안 된다
    @Column(unique = true, length = 36, nullable = false)
    private String token;

    // 토큰 주인. 한 회원이 기기마다 토큰을 따로 가질 수 있다
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    // 토큰이 만료되는 시각이다
    // Instant는 시간대 없이 한 순간을 나타내므로 서버 시간대가 바뀌어도 지금 시각과 비교한 결과가 같다
    @Column(nullable = false)
    private Instant expiresAt;

    @Builder
    public RefreshToken(String token, User user, Instant expiresAt) {
        this.token = token;
        this.user = user;
        this.expiresAt = expiresAt;
    }

    // 만료 판단은 이 메서드 한 곳에서만 한다
    public boolean isExpired() {
        // 만료 시각이 지금보다 앞이면(isBefore) 이미 만료된 토큰이다
        return expiresAt.isBefore(Instant.now());
    }
}