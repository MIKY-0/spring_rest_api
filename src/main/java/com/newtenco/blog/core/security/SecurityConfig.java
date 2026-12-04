package com.newtenco.blog.core.security;

import com.newtenco.blog.core.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@RequiredArgsConstructor
@Configuration
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final SecurityErrorHandler securityErrorHandler;

    // 비밀번호를 암호화하는 객체다. 회원가입과 로그인에서 주입받아 쓴다
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // H2 콘솔만 맡는 체인이다. dev 설정으로 실행할 때만 등록된다
    @Bean
    @Order(1)
    @Profile("dev")
    public SecurityFilterChain h2ConsoleFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/h2-console/**");
        http.csrf(csrf -> csrf.disable());
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    // 나머지 모든 요청을 맡는 체인이다
    @Bean
    @Order(2)
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
        http.formLogin(form -> form.disable());
        http.httpBasic(basic -> basic.disable());

        // 세션을 만들지 않고, 세션에서 인증 정보를 읽지도 않는다
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 토큰을 확인하는 필터를 넣는다
        // 빈으로 등록하지 않고 여기서 만들어 이 체인에만 넣는다
        // 넣는 자리는 UsernamePasswordAuthenticationFilter(폼 로그인을 처리하는 필터)의 바로 앞이다
        // 이 체인에는 폼 로그인을 넣지 않았으므로 그 필터는 없다. 자리를 정하는 기준으로만 쓴다
        http.addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        // 필터 단계에서 막힌 요청도 Resp 모양으로 응답한다
        // 인증 정보가 없으면 401이고, 인증 정보는 있는데 권한이 없으면 403이다
        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler));

        // 주소 규칙이다. 위에서부터 비교해 처음 맞는 규칙 하나만 적용한다
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/join", "/login", "/check-username").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/boards/**").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll());
        return http.build();
    }
}