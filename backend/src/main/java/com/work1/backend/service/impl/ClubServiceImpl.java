package com.work1.backend.service.impl;

import com.work1.backend.common.BizException;
import com.work1.backend.common.ResultCode;
import com.work1.backend.mapper.ClubMapper;
import com.work1.backend.service.ClubService;
import com.work1.backend.util.UserContext;
import com.work1.backend.vo.ClubVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClubServiceImpl implements ClubService {

    private final ClubMapper clubMapper;

    @Override
    public List<ClubVO> listClubs(String keyword) {
        String kw = (keyword == null) ? null : keyword.trim();
        return clubMapper.selectClubList(UserContext.getUserId(), kw);
    }

    @Override
    public ClubVO getClubDetail(Long clubId) {
        ClubVO vo = clubMapper.selectClubDetail(clubId, UserContext.getUserId());
        if (vo == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "社团不存在");
        }
        return vo;
    }

    @Override
    public List<ClubVO> listMyClubs() {
        return clubMapper.selectMyClubs(UserContext.getUserId());
    }
}
