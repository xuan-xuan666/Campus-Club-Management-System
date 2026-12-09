package com.work1.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.work1.backend.common.BizException;
import com.work1.backend.common.PageParams;
import com.work1.backend.common.PageResult;
import com.work1.backend.common.ResultCode;
import com.work1.backend.dto.ClubCreateDTO;
import com.work1.backend.dto.ClubUpdateDTO;
import com.work1.backend.entity.Club;
import com.work1.backend.entity.User;
import com.work1.backend.mapper.ClubMapper;
import com.work1.backend.mapper.ClubMemberMapper;
import com.work1.backend.mapper.UserMapper;
import com.work1.backend.service.SuperService;
import com.work1.backend.util.UserContext;
import com.work1.backend.vo.SuperClubVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SuperServiceImpl implements SuperService {

    private static final String ROLE_CLUB_ADMIN = "CLUB_ADMIN";

    private final ClubMapper clubMapper;
    private final UserMapper userMapper;
    private final ClubMemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<SuperClubVO> listClubs(String keyword, Integer page, Integer size) {
        requireSuperAdmin();
        int pageNum = PageParams.page(page);
        int pageSize = PageParams.size(size);
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;

        PageHelper.startPage(pageNum, pageSize);
        List<SuperClubVO> list = clubMapper.selectForSuper(kw);
        PageInfo<SuperClubVO> info = new PageInfo<>(list);
        return PageResult.of(info.getList(), info.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createClub(ClubCreateDTO dto) {
        requireSuperAdmin();

        String name = dto.getName().trim();
        String username = dto.getAdminUsername().trim();

        // 先查一次给出友好提示；并发情况下由唯一索引兜底
        if (clubMapper.countByName(name, null) > 0) {
            throw new BizException("社团名称已存在：" + name);
        }
        if (userMapper.countByUsername(username) > 0) {
            throw new BizException("管理员账号已存在：" + username);
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(dto.getAdminPassword()));
        admin.setRealName(dto.getAdminRealName().trim());
        admin.setRole(ROLE_CLUB_ADMIN);
        trackDuplicate("管理员账号已存在：" + username, () -> userMapper.insert(admin));

        Club club = new Club();
        club.setName(name);
        club.setCategory(StringUtils.hasText(dto.getCategory()) ? dto.getCategory().trim() : null);
        club.setDescription(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);
        club.setAdminId(admin.getId());
        club.setStatus(1);
        trackDuplicate("社团名称已存在：" + name, () -> clubMapper.insert(club));

        // 管理员本身也是社团成员，否则"成员名单"里看不到管理员
        memberMapper.insert(club.getId(), admin.getId(), "ADMIN");

        log.info("超管创建社团: clubId={}, name={}, adminId={}, adminUsername={}",
                club.getId(), name, admin.getId(), username);
        return club.getId();
    }

    @Override
    public void updateClub(Long clubId, ClubUpdateDTO dto) {
        requireSuperAdmin();
        requireClub(clubId);

        String name = dto.getName().trim();
        if (clubMapper.countByName(name, clubId) > 0) {
            throw new BizException("社团名称已存在：" + name);
        }
        clubMapper.update(clubId,
                name,
                StringUtils.hasText(dto.getCategory()) ? dto.getCategory().trim() : null,
                StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);
        log.info("超管修改社团: clubId={}, name={}", clubId, name);
    }

    @Override
    public void updateStatus(Long clubId, Integer status) {
        requireSuperAdmin();
        requireClub(clubId);
        clubMapper.updateStatus(clubId, status);
        log.info("超管{}社团: clubId={}", status == 1 ? "启用" : "停用", clubId);
    }

    private SuperClubVO requireClub(Long clubId) {
        SuperClubVO club = clubMapper.selectSuperClubById(clubId);
        if (club == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "社团不存在");
        }
        return club;
    }

    private void requireSuperAdmin() {
        if (!UserContext.isSuperAdmin()) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "只有超级管理员可以执行该操作");
        }
    }

    /** 把唯一索引冲突翻译成业务提示，避免直接抛 500 */
    private void trackDuplicate(String message, Runnable action) {
        try {
            action.run();
        } catch (DuplicateKeyException e) {
            throw new BizException(message);
        }
    }
}
