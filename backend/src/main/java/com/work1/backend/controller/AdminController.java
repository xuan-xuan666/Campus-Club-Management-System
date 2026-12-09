package com.work1.backend.controller;

import com.work1.backend.common.PageResult;
import com.work1.backend.common.R;
import com.work1.backend.dto.HandleDTO;
import com.work1.backend.service.AdminService;
import com.work1.backend.service.MemberService;
import com.work1.backend.vo.AdminApplyVO;
import com.work1.backend.vo.AdminClubVO;
import com.work1.backend.vo.MemberVO;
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

import java.util.List;

/**
 * 社团管理员端接口。
 * <p>
 * 路径统一在 /api/admin/** 下，AuthInterceptor 已经先做了一次
 * "是不是 CLUB_ADMIN" 的粗粒度校验；Service 里还会再校验
 * "这条申请是不是我社团的"，两层都要有。
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final MemberService memberService;

    /** 待审批列表，status 默认 PENDING，也可传 APPROVED / REJECTED / CANCELLED */
    @GetMapping("/applications")
    public R<PageResult<AdminApplyVO>> applications(@RequestParam(required = false) String status,
                                                    @RequestParam(required = false) Integer page,
                                                    @RequestParam(required = false) Integer size) {
        return R.ok(adminService.listApplications(status, page, size));
    }

    /** 同意：申请状态改为 APPROVED，同时写入成员表 */
    @PostMapping("/applications/{id}/approve")
    public R<Void> approve(@PathVariable Long id,
                           @RequestBody(required = false) @Valid HandleDTO dto) {
        adminService.approve(id, dto == null ? null : dto.getRemark());
        return R.ok("已通过该申请", null);
    }

    /** 拒绝 */
    @PostMapping("/applications/{id}/reject")
    public R<Void> reject(@PathVariable Long id,
                          @RequestBody(required = false) @Valid HandleDTO dto) {
        adminService.reject(id, dto == null ? null : dto.getRemark());
        return R.ok("已拒绝该申请", null);
    }

    /** 我的社团信息（含成员数、待审批数） */
    @GetMapping("/myclub")
    public R<AdminClubVO> myClub() {
        return R.ok(adminService.myClub());
    }

    /** 成员列表，分页 */
    @GetMapping("/members")
    public R<PageResult<MemberVO>> members(@RequestParam(required = false) Integer page,
                                           @RequestParam(required = false) Integer size) {
        return R.ok(adminService.members(page, size));
    }

    /** 移除成员 */
    @DeleteMapping("/members/{userId}")
    public R<Void> removeMember(@PathVariable Long userId) {
        memberService.removeMember(userId);
        return R.ok("已移除该成员", null);
    }

    /** 转让社团管理员 */
    @PostMapping("/members/{userId}/transfer-admin")
    public R<Void> transferAdmin(@PathVariable Long userId) {
        memberService.transferAdmin(userId);
        return R.ok("管理员已转让，双方重新登录后生效", null);
    }
}
