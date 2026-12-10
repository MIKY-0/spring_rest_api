package com.newtenco.blog.user;

import com.newtenco.blog.auth.RefreshTokenService;
import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.JwtUtil;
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
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public UserResponse.JoinDTO 회원가입(UserRequest.JoinDTO reqDTO) {
        if (userRepository.existsByUsername(reqDTO.username())) {
            throw new ApiException(ErrorCode.USERNAME_DUPLICATE);
        }
        String encPassword = passwordEncoder.encode(reqDTO.password());
        User user = userRepository.save(reqDTO.toEntity(encPassword));
        return new UserResponse.JoinDTO(user);
    }

    // 리프레시 토큰을 저장하므로 쓰기 트랜잭션이다
    @Transactional
    public UserResponse.LoginDTO 로그인(UserRequest.LoginDTO reqDTO) {
        User user = userRepository.findByUsername(reqDTO.username())
                .orElseThrow(() -> new ApiException(ErrorCode.LOGIN_FAILED));
        // matches(받은 비밀번호, 저장된 해시): 해시 안의 솔트로 받은 비밀번호를 다시 해시해 비교한다
        if (!passwordEncoder.matches(reqDTO.password(), user.getPassword())) {
            throw new ApiException(ErrorCode.LOGIN_FAILED);
        }
        String accessToken = jwtUtil.create(user);
        String refreshToken = refreshTokenService.발급(user);
        return new UserResponse.LoginDTO(accessToken, refreshToken, new UserResponse.UserDTO(user));
    }

    public UserResponse.UserDTO 내정보(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        return new UserResponse.UserDTO(user);
    }

    @Transactional
    public UserResponse.UserDTO 내정보수정(UserRequest.UpdateDTO reqDTO, Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        user.changeEmail(reqDTO.email());
        // 비밀번호는 입력했을 때만 바꾸고, 저장하는 값은 회원가입처럼 BCrypt 해시다
        if (reqDTO.isPasswordChange()) {
            user.changePassword(passwordEncoder.encode(reqDTO.password()));
        }

        // 옛 비밀번호로 받은 리프레시 토큰으로는 더 이상 로그인 상태를 이어 갈 수 없게 한다
        refreshTokenService.모두폐기(userId);
        return new UserResponse.UserDTO(user);
    }

    public UserResponse.AvailableDTO 유저네임중복체크(String username) {
        boolean available = !userRepository.existsByUsername(username);
        return new UserResponse.AvailableDTO(available);
    }
}