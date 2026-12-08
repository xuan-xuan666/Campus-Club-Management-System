package com.work1.backend.controller;

import com.work1.backend.common.PageResult;
import com.work1.backend.common.R;
import com.work1.backend.dto.ApplyDTO;
import com.work1.backend.service.ApplyService;
import com.work1.backend.vo.ApplyVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学生的申请相关操作。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApplyController {

    private final ApplyService applyService;

    /** 向社团提交加入申请 */
    @PostMapping("/clubs/{clubId}/apply")
    public R<Long> apply(@PathVariable Long clubId, @RequestBody @Valid ApplyDTO dto) {
        return R.ok("申请已提交，等待管理员审核", applyService.apply(clubId, dto));
    }

    /** 我的申请记录，分页 */
    @GetMapping("/my/applications")
    public R<PageResult<ApplyVO>> myApplications(@RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size) {
        return R.ok(applyService.listMyApplications(page, size));
    }

    /** 撤回申请 */
    @PostMapping("/my/applications/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        applyService.cancel(id);
        return R.ok("已撤回申请", null);
    }
}
