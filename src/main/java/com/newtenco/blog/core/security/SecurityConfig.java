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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@RequiredArgsConstructor
@Configuration
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final SecurityErrorHandler securityErrorHandler;
    private final RespCorsProcessor respCorsProcessor;

    // 비밀번호를 암호화하는 객체다. 회원가입과 로그인에서 주입받아 쓴다
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS 규칙을 만든다. 다른 출처의 화면이 이 API를 부를 때 이 규칙을 따른다
    // 빈으로 등록하지 않는다
    // 이 타입의 빈이 있으면 Spring Security가 모든 체인에 CorsFilter를 하나씩 더 넣는다
    private CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // 응답을 읽어도 되는 출처를 정한다
        // 스킴·호스트·포트를 정확히 적고, 끝에 /를 붙이지 않는다
        config.setAllowedOrigins(List.of("http://localhost:5173"));

        // 본 요청에 쓸 수 있는 메서드를 정한다
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));

        // 본 요청에 실을 수 있는 헤더를 정한다
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        // 화면의 JavaScript가 읽어도 되는 응답 헤더를 정한다
        // 이 줄이 있어야 화면이 로그인 응답의 토큰을 읽는다
        // 화면의 JavaScript가 읽어도 되는 응답 헤더. 로그인·재발급 응답의 두 토큰을 읽게 한다
        config.setExposedHeaders(List.of("Authorization" , "Refresh-Token"));

        // 모든 주소에 같은 규칙을 쓴다
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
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
        // CORS 규칙을 적용하는 필터를 직접 만든다. http.cors()가 만드는 필터와 같은 것이다
        // 거절 응답은 RespCorsProcessor가 쓰도록 바꿔 끼운다
        // 사전 요청은 토큰을 확인하는 JwtAuthenticationFilter에 닿기 전에 이 필터에서 응답을 받는다
        CorsFilter corsFilter = new CorsFilter(corsConfigurationSource());
        corsFilter.setCorsProcessor(respCorsProcessor);
        http.addFilter(corsFilter);
        http.csrf(csrf -> csrf.disable());
        http.formLogin(form -> form.disable());
        http.httpBasic(basic -> basic.disable());

        // 기본 로그아웃 필터를 뺀다. 그래야 /logout 요청이 AuthController까지 온다
        http.logout(logout -> logout.disable());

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

                // 액세스 토큰이 만료된 뒤에 부르는 주소. 누구인지는 본문의 리프레시 토큰으로 확인한다
                .requestMatchers(HttpMethod.POST, "/reissue", "/logout").permitAll()

                // 관리자 주소는 /api/** 보다 먼저 적는다. 아래에 두면 /api/**에 먼저 걸려 로그인만 하면 통과한다
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll());
        return http.build();
    }
}