package com.work1.backend.controller;

import com.work1.backend.common.PageResult;
import com.work1.backend.common.R;
import com.work1.backend.dto.PostCreateDTO;
import com.work1.backend.service.PostService;
import com.work1.backend.vo.PostVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 社团管理员：公告管理。
 */
@RestController
@RequestMapping("/api/admin/posts")
@RequiredArgsConstructor
public class AdminPostController {

    private final PostService postService;

    /** 我社团的公告列表，分页 */
    @GetMapping
    public R<PageResult<PostVO>> list(@RequestParam(required = false) Integer page,
                                      @RequestParam(required = false) Integer size) {
        return R.ok(postService.listMyClubPosts(page, size));
    }

    /** 发布公告 */
    @PostMapping
    public R<Long> create(@RequestBody @Valid PostCreateDTO dto) {
        return R.ok("公告已发布", postService.create(dto));
    }

    /** 删除公告 */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return R.ok("公告已删除", null);
    }
}
