package com.newtenco.blog.board;

import com.newtenco.blog.core.security.LoginUser;
import com.newtenco.blog.core.util.Resp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class BoardController {

    private final BoardService boardService;

    @GetMapping("/api/boards")
    public ResponseEntity<Resp<BoardResponse.PageDTO>> list(
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "keyword", defaultValue = "") String keyword) {
        return Resp.ok(boardService.글목록(page, keyword));
    }

    // 누구나 부르는 주소라 loginUser가 null일 수 있다(토큰이 없거나 확인에 실패한 요청)
    @GetMapping("/api/boards/{id}")
    public ResponseEntity<Resp<BoardResponse.DetailDTO>> detail(
            @AuthenticationPrincipal LoginUser loginUser,
            @PathVariable("id") Integer id) {
        Integer loginUserId = loginUser == null ? null : loginUser.id();
        return Resp.ok(boardService.글상세(id, loginUserId));
    }

    // 작성자는 요청 본문이 아니라 토큰에서 꺼낸다
    @PostMapping("/api/boards")
    public ResponseEntity<Resp<BoardResponse.DetailDTO>> save(
            @AuthenticationPrincipal LoginUser loginUser,
            @Valid @RequestBody BoardRequest.SaveDTO reqDTO) {
        return Resp.ok(boardService.글쓰기(reqDTO, loginUser.id()));
    }

    @PutMapping("/api/boards/{id}")
    public ResponseEntity<Resp<BoardResponse.DetailDTO>> update(
            @AuthenticationPrincipal LoginUser loginUser,
            @PathVariable("id") Integer id,
            @Valid @RequestBody BoardRequest.UpdateDTO reqDTO) {
        return Resp.ok(boardService.글수정(id, reqDTO, loginUser.id()));
    }

    // 지운 뒤에는 돌려줄 데이터가 없으므로 body는 null이다
    @DeleteMapping("/api/boards/{id}")
    public ResponseEntity<Resp<Void>> delete(
            @AuthenticationPrincipal LoginUser loginUser,
            @PathVariable("id") Integer id) {
        boardService.글삭제(id, loginUser.id());
        return Resp.ok(null);
    }
}