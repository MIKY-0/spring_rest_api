package com.newtenco.blog.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserApiIntegrationTest {

    private static final String JOIN_JSON = """
            {"username":"love","password":"1234","email":"love@metacoding.com"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    @DisplayName("회원가입은 새 회원의 id·username·email을 돌려주고 비밀번호는 돌려주지 않는다")
    void join() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JOIN_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.body.id").isNumber())
                .andExpect(jsonPath("$.body.username").value("love"))
                .andExpect(jsonPath("$.body.email").value("love@metacoding.com"))
                .andExpect(jsonPath("$.body.password").doesNotExist());
    }

    @Test
    @Transactional
    @DisplayName("회원가입한 비밀번호는 BCrypt 해시로 저장되고 원래 비밀번호와 맞는다")
    void join_passwordEncoded() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JOIN_JSON))
                .andExpect(status().isOk());

        User user = userRepository.findByUsername("love").orElseThrow();
        assertThat(user.getPassword()).startsWith("$2a$10$").hasSize(60);
        assertThat(passwordEncoder.matches("1234", user.getPassword())).isTrue();
    }
}