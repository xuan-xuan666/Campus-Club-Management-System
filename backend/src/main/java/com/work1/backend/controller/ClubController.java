package com.work1.backend.controller;

import com.work1.backend.common.PageResult;
import com.work1.backend.common.R;
import com.work1.backend.service.ClubService;
import com.work1.backend.service.MemberService;
import com.work1.backend.vo.ClubVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 社团浏览（学生、管理员都能看）。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;
    private final MemberService memberService;

    /** 社团广场，keyword 可按名称或分类模糊搜索；page 从 1 开始，size 上限 100 */
    @GetMapping("/clubs")
    public R<PageResult<ClubVO>> listClubs(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer page,
                                           @RequestParam(required = false) Integer size) {
        return R.ok(clubService.listClubs(keyword, page, size));
    }

    @GetMapping("/clubs/{id}")
    public R<ClubVO> clubDetail(@PathVariable Long id) {
        return R.ok(clubService.getClubDetail(id));
    }

    /** 我已加入的社团 */
    @GetMapping("/my/clubs")
    public R<List<ClubVO>> myClubs() {
        return R.ok(clubService.listMyClubs());
    }

    /** 退出社团（仅学生） */
    @PostMapping("/my/clubs/{clubId}/leave")
    public R<Void> leave(@PathVariable Long clubId) {
        memberService.leave(clubId);
        return R.ok("已退出该社团", null);
    }
}
