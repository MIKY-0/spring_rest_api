package com.newtenco.blog.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Integer> {

    // 재발급: 새 액세스 토큰을 만들려면 주인 회원이 필요하므로 함께 읽는다
    @Query("select rt from RefreshToken rt join fetch rt.user where rt.token = :token")
    Optional<RefreshToken> findByTokenJoinUser(@Param("token") String token);

    // 로그아웃: 지울 행을 회원 정보 없이 토큰만으로 찾는다
    Optional<RefreshToken> findByToken(String token);

    // 비밀번호 변경: 그 회원의 리프레시 토큰을 delete 한 번으로 모두 지운다
    @Modifying
    @Query("delete from RefreshToken rt where rt.user.id = :userId")
    int deleteByUserId(@Param("userId") Integer userId);
}