package com.newtenco.blog.admin;

import com.newtenco.blog.board.Board;
import com.newtenco.blog.board.BoardRepository;
import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.user.User;
import com.newtenco.blog.user.UserRepository;
import com.newtenco.blog.user.UserRequest;
import com.newtenco.blog.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class AdminService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    // 15장 글삭제()에서 작성자 검사만 뺐다. 댓글은 Board.replies의 cascade로 함께 지워진다(16장)
    @Transactional
    public void 관리자글삭제(Integer id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.BOARD_NOT_FOUND));
        boardRepository.delete(board);
    }

    @Transactional
    public UserResponse.RolesDTO 역할수정(Integer userId, UserRequest.RolesDTO reqDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        user.changeRoles(reqDTO.roles());
        return new UserResponse.RolesDTO(user);
    }
}