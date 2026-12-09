package com.work1.backend.service.impl;

import com.work1.backend.common.BizException;
import com.work1.backend.common.ResultCode;
import com.work1.backend.entity.Club;
import com.work1.backend.mapper.ClubApplyMapper;
import com.work1.backend.mapper.ClubMapper;
import com.work1.backend.mapper.ClubMemberMapper;
import com.work1.backend.mapper.UserMapper;
import com.work1.backend.service.MemberService;
import com.work1.backend.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private static final String ROLE_MEMBER = "MEMBER";
    private static final String ROLE_CLUB_ADMIN_IN_CLUB = "ADMIN";
    private static final String ROLE_STUDENT = "STUDENT";
    private static final String ROLE_CLUB_ADMIN = "CLUB_ADMIN";

    private final ClubMapper clubMapper;
    private final ClubMemberMapper memberMapper;
    private final ClubApplyMapper applyMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leave(Long clubId) {
        if (!UserContext.isStudent()) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "只有学生可以退出社团");
        }
        Long userId = UserContext.getUserId();

        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "社团不存在");
        }
        if (memberMapper.exists(clubId, userId) == 0) {
            throw new BizException("你还不是该社团成员");
        }
        if (ROLE_CLUB_ADMIN_IN_CLUB.equals(memberMapper.selectRole(clubId, userId))) {
            throw new BizException("社团管理员不能退出自己的社团，请先转让管理员");
        }

        QuitResult result = quit(clubId, userId);
        log.info("学生退出社团: clubId={}, userId={}, memberRows={}, applyRows={}",
                clubId, userId, result.memberRows, result.applyRows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long userId) {
        Club club = requireMyClub();
        Long currentAdminId = UserContext.getUserId();

        if (userId.equals(currentAdminId)) {
            throw new BizException("不能移除自己，如需离开请先转让管理员");
        }
        if (memberMapper.exists(club.getId(), userId) == 0) {
            throw new BizException("该用户不是你社团的成员");
        }
        if (ROLE_CLUB_ADMIN_IN_CLUB.equals(memberMapper.selectRole(club.getId(), userId))) {
            throw new BizException("不能移除社团管理员");
        }

        QuitResult result = quit(club.getId(), userId);
        log.info("管理员移除成员: clubId={}, targetUserId={}, adminId={}, memberRows={}, applyRows={}",
                club.getId(), userId, currentAdminId, result.memberRows, result.applyRows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferAdmin(Long userId) {
        Club club = requireMyClub();
        Long currentAdminId = UserContext.getUserId();

        if (userId.equals(currentAdminId)) {
            throw new BizException("不能转让给自己");
        }
        if (memberMapper.exists(club.getId(), userId) == 0) {
            throw new BizException("只能转让给本社团的成员");
        }

        // 社团侧：admin_id 换成新管理员，成员角色互换
        clubMapper.updateAdminId(club.getId(), userId);
        memberMapper.updateRole(club.getId(), userId, ROLE_CLUB_ADMIN_IN_CLUB);
        memberMapper.updateRole(club.getId(), currentAdminId, ROLE_MEMBER);

        // 用户侧：新管理员升为 CLUB_ADMIN；原管理员若已不管任何社团，降回学生
        userMapper.updateRole(userId, ROLE_CLUB_ADMIN);
        if (clubMapper.selectByAdminId(currentAdminId) == null) {
            userMapper.updateRole(currentAdminId, ROLE_STUDENT);
        }

        log.info("转让社团管理员: clubId={}, from={}, to={}", club.getId(), currentAdminId, userId);
    }

    /** 退出与移除的公共动作：删成员记录 + 把已通过的申请改成已撤回 */
    private QuitResult quit(Long clubId, Long userId) {
        int memberRows = memberMapper.delete(clubId, userId);
        int applyRows = applyMapper.cancelByClubAndUser(clubId, userId);
        return new QuitResult(memberRows, applyRows);
    }

    private Club requireMyClub() {
        Club club = clubMapper.selectByAdminId(UserContext.getUserId());
        if (club == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "你还没有管理任何社团");
        }
        return club;
    }

    private record QuitResult(int memberRows, int applyRows) {
    }
}
