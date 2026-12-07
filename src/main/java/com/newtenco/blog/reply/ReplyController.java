package com.newtenco.blog.reply;

import com.newtenco.blog.core.security.LoginUser;
import com.newtenco.blog.core.util.Resp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class ReplyController {

    private final ReplyService replyService;

    // 작성자는 요청 본문이 아니라 토큰에서 꺼낸다
    @PostMapping("/api/replies")
    public ResponseEntity<Resp<ReplyResponse.DTO>> save(
            @AuthenticationPrincipal LoginUser loginUser,
            @Valid @RequestBody ReplyRequest.SaveDTO reqDTO) {
        return Resp.ok(replyService.댓글쓰기(reqDTO, loginUser.id()));
    }

    @DeleteMapping("/api/replies/{id}")
    public ResponseEntity<Resp<Void>> delete(
            @AuthenticationPrincipal LoginUser loginUser,
            @PathVariable("id") Integer id) {
        replyService.댓글삭제(id, loginUser.id());
        return Resp.ok(null);
    }
}