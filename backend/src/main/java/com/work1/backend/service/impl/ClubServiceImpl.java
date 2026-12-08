package com.work1.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.work1.backend.common.BizException;
import com.work1.backend.common.PageParams;
import com.work1.backend.common.PageResult;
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
    public PageResult<ClubVO> listClubs(String keyword, Integer page, Integer size) {
        int pageNum = PageParams.page(page);
        int pageSize = PageParams.size(size);
        String kw = (keyword == null) ? null : keyword.trim();

        // PageHelper.startPage 必须紧跟目标查询，中间不能再执行其它 SQL
        PageHelper.startPage(pageNum, pageSize);
        List<ClubVO> list = clubMapper.selectClubList(UserContext.getUserId(), kw);
        PageInfo<ClubVO> info = new PageInfo<>(list);
        return PageResult.of(info.getList(), info.getTotal(), pageNum, pageSize);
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
