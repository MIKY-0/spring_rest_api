package com.newtenco.blog.reply;

import com.newtenco.blog.board.Board;
import com.newtenco.blog.user.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReplyRequest {

    // 작성자는 받지 않는다. 토큰으로 확인한 회원이 작성자다
    public record SaveDTO(
            @NotBlank(message = "댓글을 입력해주세요")
            @Size(max = 100, message = "댓글은 100자 이하여야 합니다")
            String comment,

            @NotNull(message = "게시글 번호가 필요합니다")
            Integer boardId) {

        // 연관관계의 주인인 Reply.board에 글을 넣는다
        public Reply toEntity(User user, Board board) {
            return Reply.builder()
                    .comment(comment)
                    .user(user)
                    .board(board)
                    .build();
        }
    }
}