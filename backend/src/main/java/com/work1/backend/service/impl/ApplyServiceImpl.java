package com.work1.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.work1.backend.common.BizException;
import com.work1.backend.common.PageParams;
import com.work1.backend.common.PageResult;
import com.work1.backend.common.ResultCode;
import com.work1.backend.dto.ApplyDTO;
import com.work1.backend.entity.Club;
import com.work1.backend.entity.ClubApply;
import com.work1.backend.entity.User;
import com.work1.backend.mapper.ClubApplyMapper;
import com.work1.backend.mapper.ClubMapper;
import com.work1.backend.mapper.ClubMemberMapper;
import com.work1.backend.mapper.UserMapper;
import com.work1.backend.service.ApplyService;
import com.work1.backend.service.NotificationService;
import com.work1.backend.util.UserContext;
import com.work1.backend.vo.ApplyVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplyServiceImpl implements ApplyService {

    private final ClubMapper clubMapper;
    private final ClubApplyMapper applyMapper;
    private final ClubMemberMapper memberMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    /** 通知社团管理员：有人提交了申请 */
    private void notifyAdmin(Club club, Long studentId, Long applyId) {
        User student = userMapper.selectById(studentId);
        String name = student == null ? "有学生" : student.getRealName();
        notificationService.notifyNewApply(club.getAdminId(), name, club.getName(), applyId);
    }

    @Override
    public Long apply(Long clubId, ApplyDTO dto) {
        Long userId = UserContext.getUserId();

        // 角色边界：本系统一个账号只有一个角色，管理员不是学生，不能走申请流程
        if (UserContext.isClubAdmin()) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "社团管理员不能申请加入社团");
        }

        Club club = clubMapper.selectById(clubId);
        if (club == null || club.getStatus() == null || club.getStatus() != 1) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "社团不存在或已停止招新");
        }
        if (club.getAdminId().equals(userId)) {
            throw new BizException("你是该社团的管理员，无需申请");
        }
        if (memberMapper.exists(clubId, userId) > 0) {
            throw new BizException("你已经是该社团成员");
        }

        String reason = dto.getReason().trim();
        // 防止重复申请
        ClubApply existing = applyMapper.selectByClubAndUser(clubId, userId);

        if (existing == null) {
            ClubApply apply = new ClubApply();
            apply.setClubId(clubId);
            apply.setUserId(userId);
            apply.setReason(reason);
            apply.setStatus("PENDING");
            try {
                applyMapper.insert(apply);
            } catch (DuplicateKeyException e) {
                // 唯一索引 uk_club_user 兜底：并发连点提交时只有一个能成功
                throw new BizException("你的申请已提交，请勿重复操作");
            }
            log.info("提交入社申请: applyId={}, clubId={}, userId={}", apply.getId(), clubId, userId);
            notifyAdmin(club, userId, apply.getId());
            return apply.getId();
        }

        switch (existing.getStatus()) {
            case "PENDING" -> throw new BizException("你的申请正在审核中，请勿重复提交");
            case "APPROVED" -> throw new BizException("你已经是该社团成员");
            default -> {
                // REJECTED / CANCELLED：把原记录改回待审批，不新增行
                int rows = applyMapper.resubmit(existing.getId(), reason);
                if (rows == 0) {
                    throw new BizException("申请状态已变化，请刷新后重试");
                }
                log.info("重新提交入社申请: applyId={}, clubId={}, userId={}", existing.getId(), clubId, userId);
                notifyAdmin(club, userId, existing.getId());
                return existing.getId();
            }
        }
    }

    @Override
    public PageResult<ApplyVO> listMyApplications(Integer page, Integer size) {
        int pageNum = PageParams.page(page);
        int pageSize = PageParams.size(size);

        PageHelper.startPage(pageNum, pageSize);
        List<ApplyVO> list = applyMapper.selectMyApplications(UserContext.getUserId());
        PageInfo<ApplyVO> info = new PageInfo<>(list);
        info.getList().forEach(ApplyVO::fillDisplayFields);
        return PageResult.of(info.getList(), info.getTotal(), pageNum, pageSize);
    }

    @Override
    public void cancel(Long applyId) {
        int rows = applyMapper.cancel(applyId, UserContext.getUserId());
        if (rows == 0) {
            // 不是自己的申请 / 不存在 / 已不是待审批，统一一句提示，不暴露别人的申请是否存在
            throw new BizException("撤回失败：申请不存在或当前状态不允许撤回");
        }
        log.info("撤回申请: applyId={}, userId={}", applyId, UserContext.getUserId());
    }
}
