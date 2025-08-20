package org.iclass.myboard.controller;

import lombok.RequiredArgsConstructor;
import org.iclass.myboard.dto.CommunityDto;
import org.iclass.myboard.mapper.CommunityMapper;
import org.iclass.myboard.mapper.CommunityCommentMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// [UNCHANGED]
@Controller
@RequiredArgsConstructor
@RequestMapping("/board")
public class CommunityController {

    private final CommunityMapper communityMapper;
    private final CommunityCommentMapper commentMapper;

    // 목록
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page, Model model) {
        int pageSize = 10;
        int start = (page - 1) * pageSize + 1;
        int end = start + (pageSize - 1);
        model.addAttribute("list", communityMapper.findPage(start, end));
        model.addAttribute("total", communityMapper.countAll());
        model.addAttribute("page", page);
        return "board/list";
    }

    // 상세
    @GetMapping("/{idx}")
    public String detail(@PathVariable long idx, Model model, RedirectAttributes ra) { // [CHANGED] ra 추가
        var post = communityMapper.findById(idx); // [ADDED] 존재 확인을 위해 먼저 조회
        if (post == null) { // [ADDED]
            ra.addFlashAttribute("error", "존재하지 않는 글입니다.");
            return "redirect:/board";
        }
        communityMapper.increaseReadCount(idx); // [CHANGED] 조회수는 존재 확인 후 증가
        model.addAttribute("post", post); // [CHANGED] 이미 조회한 객체 재사용
        model.addAttribute("comments", commentMapper.findByPost(idx));
        return "board/detail";
    }

    // 글쓰기 폼
    @GetMapping("/write")
    public String writeForm(Model model) {
        model.addAttribute("form", new CommunityDto());
        return "board/write";
    }

    // 글쓰기 저장
    @PostMapping("/write")
    public String write(@ModelAttribute CommunityDto form, RedirectAttributes ra) { // [CHANGED] ra 추가(알림용)
        if (form.getIp() == null)
            form.setIp("127.0.0.1");
        communityMapper.insert(form);
        ra.addFlashAttribute("message", "글이 등록되었습니다."); // [ADDED]
        return "redirect:/board";
    }

    // 수정 폼
    @GetMapping("/{idx}/edit")
    public String editForm(@PathVariable("idx") long idx, Model model, RedirectAttributes ra) {
        var post = communityMapper.findById(idx);
        if (post == null) {
            ra.addFlashAttribute("error", "존재하지 않는 글입니다.");
            return "redirect:/board";
        }
        model.addAttribute("form", post);
        return "board/edit";
    }

    // 수정 저장
    @PostMapping("/{idx}/edit")
    public String edit(@PathVariable("idx") long idx,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            RedirectAttributes ra) {
        var dto = communityMapper.findById(idx);
        if (dto == null) {
            ra.addFlashAttribute("error", "존재하지 않는 글입니다.");
            return "redirect:/board";
        }
        dto.setTitle(title);
        dto.setContent(content);
        communityMapper.update(dto);
        ra.addFlashAttribute("message", "글이 수정되었습니다."); // [ADDED]
        return "redirect:/board/" + idx;
    }

    // 🔻🔻🔻 여기부터 삭제 관련 추가 🔻🔻🔻

    /**
     * 글 삭제
     * - 댓글이 남아 있으면 외래키 제약/데이터 무결성 문제가 생길 수 있으므로
     * 현재 보유한 메서드(댓글 목록 조회 + 단건 삭제)를 이용해 댓글을 먼저 모두 삭제 후 본문 삭제합니다.
     */
    @PostMapping("/{idx}/delete") // [ADDED]
    public String delete(@PathVariable("idx") long idx, RedirectAttributes ra) { // [ADDED]
        var post = communityMapper.findById(idx); // [ADDED]
        if (post == null) { // [ADDED]
            ra.addFlashAttribute("error", "존재하지 않는 글입니다.");
            return "redirect:/board";
        }

        // 댓글 먼저 제거 (이미 있는 findByPost / delete 활용)
        var comments = commentMapper.findByPost(idx); // [ADDED]
        if (comments != null) { // [ADDED]
            for (var c : comments) {
                commentMapper.delete(c.getIdx());
            }
        }

        // 본문 삭제
        communityMapper.delete(idx); // [ADDED]
        ra.addFlashAttribute("message", "글이 삭제되었습니다."); // [ADDED]
        return "redirect:/board"; // [ADDED]
    }

    /**
     * 댓글 삭제
     * - 상세 페이지에서 댓글마다 삭제 버튼을 만들고 action을
     * POST /board/{idx}/comments/{cid}/delete 로 연결하면 됩니다.
     */
    @PostMapping("/{idx}/comments/{cid}/delete") // [ADDED]
    public String deleteComment(@PathVariable("idx") long idx,
            @PathVariable("cid") long commentIdx,
            RedirectAttributes ra) { // [ADDED]
        var post = communityMapper.findById(idx); // [ADDED]
        if (post == null) {
            ra.addFlashAttribute("error", "존재하지 않는 글입니다.");
            return "redirect:/board";
        }
        // 단건 삭제
        commentMapper.delete(commentIdx); // [ADDED]
        // 댓글 수 동기화(정확도 우선) 또는 -1 로직 중 택1
        communityMapper.updateCommentCountSync(idx); // [ADDED]
        ra.addFlashAttribute("message", "댓글이 삭제되었습니다."); // [ADDED]
        return "redirect:/board/" + idx + "#comments"; // [ADDED]
    }

    // 🔺🔺🔺 삭제 관련 추가 끝 🔺🔺🔺

    // 댓글 등록
    @PostMapping("/{idx}/comments")
    public String addComment(@PathVariable("idx") long idx,
            @RequestParam("writer") String writer,
            @RequestParam("content") String content,
            jakarta.servlet.http.HttpServletRequest request,
            RedirectAttributes ra) { // [CHANGED] ra 추가(알림용)
        org.iclass.myboard.dto.CommunityCommentDto c = new org.iclass.myboard.dto.CommunityCommentDto();
        c.setMref(idx);
        c.setWriter(writer);
        c.setContent(content);
        c.setIp(request.getRemoteAddr());

        commentMapper.insert(c);
        communityMapper.updateCommentCountSync(idx); // [CHANGED] 정확한 동기화로 통일
        ra.addFlashAttribute("message", "댓글이 등록되었습니다."); // [ADDED]
        return "redirect:/board/" + idx + "#comments";
    }

}
