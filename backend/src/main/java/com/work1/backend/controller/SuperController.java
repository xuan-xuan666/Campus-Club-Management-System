package com.work1.backend.controller;

import com.work1.backend.common.PageResult;
import com.work1.backend.common.R;
import com.work1.backend.dto.ClubCreateDTO;
import com.work1.backend.dto.ClubStatusDTO;
import com.work1.backend.dto.ClubUpdateDTO;
import com.work1.backend.service.SuperService;
import com.work1.backend.vo.SuperClubVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 超级管理员端：社团的创建、编辑、启用/停用。
 * <p>
 * /api/super/** 由 AuthInterceptor 限定为 SUPER_ADMIN，
 * Service 里再校验一次，防止绕过拦截器直接调用。
 */
@RestController
@RequestMapping("/api/super")
@RequiredArgsConstructor
public class SuperController {

    private final SuperService superService;

    /** 全部社团（含停用），keyword 可搜名称/分类/管理员姓名 */
    @GetMapping("/clubs")
    public R<PageResult<SuperClubVO>> listClubs(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Integer page,
                                                @RequestParam(required = false) Integer size) {
        return R.ok(superService.listClubs(keyword, page, size));
    }

    /** 创建社团：同时创建管理员账号并加入成员表 */
    @PostMapping("/clubs")
    public R<Long> createClub(@RequestBody @Valid ClubCreateDTO dto) {
        return R.ok("社团创建成功", superService.createClub(dto));
    }

    /** 修改社团基本信息 */
    @PutMapping("/clubs/{id}")
    public R<Void> updateClub(@PathVariable Long id, @RequestBody @Valid ClubUpdateDTO dto) {
        superService.updateClub(id, dto);
        return R.ok("已保存", null);
    }

    /** 启用 / 停用 */
    @PostMapping("/clubs/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody @Valid ClubStatusDTO dto) {
        superService.updateStatus(id, dto.getStatus());
        return R.ok(dto.getStatus() == 1 ? "已启用该社团" : "已停用该社团", null);
    }
}
