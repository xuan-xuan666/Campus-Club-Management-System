package com.work1.backend.service;

import com.work1.backend.vo.ClubVO;

import java.util.List;

public interface ClubService {

    /** 社团广场：可按名称/分类搜索，带成员数和我与社团的关系 */
    List<ClubVO> listClubs(String keyword);

    /** 社团详情 */
    ClubVO getClubDetail(Long clubId);

    /** 我已加入的社团 */
    List<ClubVO> listMyClubs();
}
