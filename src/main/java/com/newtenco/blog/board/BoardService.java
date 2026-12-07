package com.newtenco.blog.board;

import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.user.User;
import com.newtenco.blog.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    public BoardResponse.PageDTO 글목록(Integer page, String keyword) {
        if (page < 0) {
            throw new ApiException(ErrorCode.INVALID_INPUT);
        }
        Pageable pageable = PageRequest.of(page, 3, Sort.by(Sort.Direction.DESC, "id"));
        return new BoardResponse.PageDTO(boardRepository.findAllJoinUser(keyword, pageable));
    }

    // loginUserId는 로그인하지 않은 요청이면 null이다
    public BoardResponse.DetailDTO 글상세(Integer id, Integer loginUserId) {
        Board board = boardRepository.findByIdJoinUserAndReplies(id)
                .orElseThrow(() -> new ApiException(ErrorCode.BOARD_NOT_FOUND));
        return new BoardResponse.DetailDTO(board, loginUserId);
    }

    @Transactional
    public BoardResponse.DetailDTO 글쓰기(BoardRequest.SaveDTO reqDTO, Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        Board board = boardRepository.save(reqDTO.toEntity(user));
        return new BoardResponse.DetailDTO(board, userId);
    }

    @Transactional
    public BoardResponse.DetailDTO 글수정(Integer id, BoardRequest.UpdateDTO reqDTO, Integer userId) {
        Board board = boardRepository.findByIdJoinUserAndReplies(id)
                .orElseThrow(() -> new ApiException(ErrorCode.BOARD_NOT_FOUND));
        // 글이 있는 것을 확인한 다음에 작성자를 비교한다
        if (!board.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.BOARD_FORBIDDEN);
        }
        // 값만 바꾼다. update 쿼리도 save()도 쓰지 않는다
        board.update(reqDTO.title(), reqDTO.content());
        return new BoardResponse.DetailDTO(board, userId);
    }

    @Transactional
    public void 글삭제(Integer id, Integer userId) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.BOARD_NOT_FOUND));
        if (!board.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.BOARD_FORBIDDEN);
        }
        boardRepository.delete(board);
    }
}