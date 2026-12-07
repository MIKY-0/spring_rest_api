package com.newtenco.blog.reply;

import com.newtenco.blog.board.Board;
import com.newtenco.blog.board.BoardRepository;
import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.user.User;
import com.newtenco.blog.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class ReplyService {

    private final ReplyRepository replyRepository;
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReplyResponse.DTO 댓글쓰기(ReplyRequest.SaveDTO reqDTO, Integer userId) {
        // 형식은 @Valid가 보았다. 그 번호의 글이 정말 있는지는 데이터베이스에 물어야 안다
        Board board = boardRepository.findById(reqDTO.boardId())
                .orElseThrow(() -> new ApiException(ErrorCode.BOARD_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        Reply reply = replyRepository.save(reqDTO.toEntity(user, board));
        return new ReplyResponse.DTO(reply);
    }

    @Transactional
    public void 댓글삭제(Integer id, Integer userId) {
        Reply reply = replyRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.REPLY_NOT_FOUND));
        // 댓글이 있는 것을 확인한 다음에 작성자를 비교한다
        if (!reply.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.REPLY_FORBIDDEN);
        }
        replyRepository.delete(reply);
    }
}