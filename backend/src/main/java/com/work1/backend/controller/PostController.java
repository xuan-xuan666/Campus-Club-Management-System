package com.work1.backend.controller;

import com.work1.backend.common.PageResult;
import com.work1.backend.common.R;
import com.work1.backend.service.PostService;
import com.work1.backend.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 社团公告（所有人可见）。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    /** 社团详情页的公告列表，任何登录用户都能看 */
    @GetMapping("/clubs/{id}/posts")
    public R<PageResult<PostVO>> clubPosts(@PathVariable Long id,
                                           @RequestParam(required = false) Integer page,
                                           @RequestParam(required = false) Integer size) {
        return R.ok(postService.listByClub(id, page, size));
    }
}
