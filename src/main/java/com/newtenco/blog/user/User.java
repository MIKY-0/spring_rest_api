package com.newtenco.blog.user;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@NoArgsConstructor
@Getter
@Entity
@Table(name = "user_tb")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, length = 20, nullable = false)
    private String username;

    @Column(length = 60, nullable = false)
    private String password;

    @Column(length = 30, nullable = false)
    private String email;

    // 역할 목록. 엔티티가 아닌 값의 모음이라 별도 테이블 user_role_tb에 한 행씩 저장한다
    @ElementCollection
    @CollectionTable(name = "user_role_tb", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20)
    private Set<Role> roles = new HashSet<>();

    @CreationTimestamp
    private Timestamp createdAt;

    // 회원가입에서 쓴다. 새 회원은 USER 역할로 시작한다
    @Builder
    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.roles.add(Role.USER);
    }

    // 내 정보 수정. 유저네임은 바꾸지 않는다
    public void changeEmail(String email) {
        this.email = email;
    }

    // 암호화한 비밀번호만 받는다
    public void changePassword(String encPassword) {
        this.password = encPassword;
    }

    // 관리자가 역할을 바꾼다. Hibernate가 넣어 둔 목록 객체는 그대로 두고 내용만 바꾼다
    public void changeRoles(Set<Role> roles) {
        this.roles.clear();
        this.roles.addAll(roles);
    }

    // 응답과 토큰에 담을 역할 목록. Set에는 순서가 없으므로 Role 선언 순서로 정렬한다
    public List<Role> roleList() {
        return roles.stream().sorted().toList();
    }
}