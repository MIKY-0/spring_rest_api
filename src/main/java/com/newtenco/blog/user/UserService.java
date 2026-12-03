package com.newtenco.blog.user;

import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse.JoinDTO 회원가입(UserRequest.JoinDTO reqDTO) {
        if (userRepository.existsByUsername(reqDTO.username())) {
            throw new ApiException(ErrorCode.USERNAME_DUPLICATE);
        }
        String encPassword = passwordEncoder.encode(reqDTO.password());
        User user = userRepository.save(reqDTO.toEntity(encPassword));
        return new UserResponse.JoinDTO(user);
    }

    public UserResponse.AvailableDTO 유저네임중복체크(String username) {
        boolean available = !userRepository.existsByUsername(username);
        return new UserResponse.AvailableDTO(available);
    }
}