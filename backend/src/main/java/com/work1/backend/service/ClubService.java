package com.work1.backend.service;

import com.work1.backend.common.PageResult;
import com.work1.backend.vo.ClubVO;

import java.util.List;

public interface ClubService {

    /** 社团广场：可按名称/分类搜索，带成员数和我与社团的关系，分页 */
    PageResult<ClubVO> listClubs(String keyword, Integer page, Integer size);

    /** 社团详情 */
    ClubVO getClubDetail(Long clubId);

    /** 我已加入的社团（数量有限，不分页） */
    List<ClubVO> listMyClubs();
}
