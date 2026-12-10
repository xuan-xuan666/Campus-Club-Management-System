package com.work1.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.work1.backend.common.BizException;
import com.work1.backend.common.PageParams;
import com.work1.backend.common.PageResult;
import com.work1.backend.common.ResultCode;
import com.work1.backend.entity.Club;
import com.work1.backend.entity.ClubApply;
import com.work1.backend.mapper.ClubApplyMapper;
import com.work1.backend.mapper.ClubMapper;
import com.work1.backend.mapper.ClubMemberMapper;
import com.work1.backend.service.AdminService;
import com.work1.backend.service.NotificationService;
import com.work1.backend.util.UserContext;
import com.work1.backend.vo.AdminApplyVO;
import com.work1.backend.vo.AdminClubVO;
import com.work1.backend.vo.MemberVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private static final Set<String> ALLOWED_STATUS =
            Set.of("PENDING", "APPROVED", "REJECTED", "CANCELLED");

    private static final String ALREADY_HANDLED = "该申请已被处理，请刷新列表";

    private final ClubMapper clubMapper;
    private final ClubApplyMapper applyMapper;
    private final ClubMemberMapper memberMapper;
    private final NotificationService notificationService;

    @Override
    public PageResult<AdminApplyVO> listApplications(String status, Integer page, Integer size) {
        String queryStatus = StringUtils.hasText(status) ? status.trim().toUpperCase() : "PENDING";
        if (!ALLOWED_STATUS.contains(queryStatus)) {
            throw new BizException(ResultCode.BAD_REQUEST.getCode(), "不支持的申请状态：" + status);
        }
        int pageNum = PageParams.page(page);
        int pageSize = PageParams.size(size);

        PageHelper.startPage(pageNum, pageSize);
        List<AdminApplyVO> list = applyMapper.selectByAdmin(requireAdminId(), queryStatus);
        PageInfo<AdminApplyVO> info = new PageInfo<>(list);
        info.getList().forEach(AdminApplyVO::fillDisplayFields);
        return PageResult.of(info.getList(), info.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long applyId, String remark) {
        ClubApply apply = lockAndCheck(applyId);

        // 条件更新：只有 PENDING 能被改，影响行数为 0 说明状态已被别人改掉
        int rows = applyMapper.updateStatus(applyId, "APPROVED", UserContext.getUserId(), trimToNull(remark));
        if (rows == 0) {
            throw new BizException(ResultCode.BIZ_ERROR.getCode(), ALREADY_HANDLED);
        }

        // 写成员表：与上面的状态变更在同一个事务里，要么都成功要么都回滚
        if (memberMapper.exists(apply.getClubId(), apply.getUserId()) == 0) {
            memberMapper.insert(apply.getClubId(), apply.getUserId(), "MEMBER");
        } else {
            log.warn("审批通过但成员记录已存在，跳过插入: applyId={}, clubId={}, userId={}",
                    applyId, apply.getClubId(), apply.getUserId());
        }
        log.info("审批通过: applyId={}, clubId={}, studentId={}, adminId={}",
                applyId, apply.getClubId(), apply.getUserId(), UserContext.getUserId());

        // 通知申请人（失败不影响审批结果，内部已兜底）
        Club club = clubMapper.selectById(apply.getClubId());
        notificationService.notifyApplyResult(apply.getUserId(), true,
                club == null ? "社团" : club.getName(), trimToNull(remark), applyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long applyId, String remark) {
        ClubApply apply = lockAndCheck(applyId);

        int rows = applyMapper.updateStatus(applyId, "REJECTED", UserContext.getUserId(), trimToNull(remark));
        if (rows == 0) {
            throw new BizException(ResultCode.BIZ_ERROR.getCode(), ALREADY_HANDLED);
        }
        log.info("审批拒绝: applyId={}, adminId={}", applyId, UserContext.getUserId());

        Club club = clubMapper.selectById(apply.getClubId());
        notificationService.notifyApplyResult(apply.getUserId(), false,
                club == null ? "社团" : club.getName(), trimToNull(remark), applyId);
    }

    @Override
    public AdminClubVO myClub() {
        AdminClubVO vo = clubMapper.selectAdminClub(requireAdminId());
        if (vo == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "你还没有管理任何社团");
        }
        return vo;
    }

    @Override
    public PageResult<MemberVO> members(Integer page, Integer size) {
        // 注意：currentClub() 会查一次数据库，必须在 startPage 之前调用，
        // 否则 PageHelper 的 ThreadLocal 会被这次查询消费掉，分页失效
        Club club = currentClub();
        int pageNum = PageParams.page(page);
        int pageSize = PageParams.size(size);

        PageHelper.startPage(pageNum, pageSize);
        List<MemberVO> list = memberMapper.selectByClubId(club.getId());
        PageInfo<MemberVO> info = new PageInfo<>(list);
        return PageResult.of(info.getList(), info.getTotal(), pageNum, pageSize);
    }

    /**
     * 锁行 + 归属校验。
     * <p>
     * 1. SELECT ... FOR UPDATE 把这条申请锁住，并发审批会串行排队；
     * 2. 校验这条申请所属社团的管理员是不是当前登录人 —— 少这一步，
     *    A 社团管理员就能审批 B 社团的申请。
     */
    private ClubApply lockAndCheck(Long applyId) {
        ClubApply apply = applyMapper.selectByIdForUpdate(applyId);
        if (apply == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "申请不存在");
        }

        Club club = clubMapper.selectById(apply.getClubId());
        if (club == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "社团不存在");
        }
        if (!club.getAdminId().equals(requireAdminId())) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "无权处理其他社团的申请");
        }
        if (!"PENDING".equals(apply.getStatus())) {
            throw new BizException(ResultCode.BIZ_ERROR.getCode(), ALREADY_HANDLED);
        }
        return apply;
    }

    private Club currentClub() {
        Club club = clubMapper.selectByAdminId(requireAdminId());
        if (club == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "你还没有管理任何社团");
        }
        return club;
    }

    private Long requireAdminId() {
        if (!UserContext.isClubAdmin()) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "只有社团管理员可以执行该操作");
        }
        return UserContext.getUserId();
    }

    private String trimToNull(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }
}
