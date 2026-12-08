package com.work1.backend.mapper;

import com.work1.backend.entity.Club;
import com.work1.backend.vo.AdminClubVO;
import com.work1.backend.vo.ClubVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClubMapper {

    /**
     * 社团广场列表。
     * 一条 SQL 同时带出成员数和"我与该社团的关系"，避免循环里再查数据库（N+1）。
     */
    List<ClubVO> selectClubList(@Param("userId") Long userId, @Param("keyword") String keyword);

    ClubVO selectClubDetail(@Param("clubId") Long clubId, @Param("userId") Long userId);

    /** 我已加入的社团 */
    List<ClubVO> selectMyClubs(@Param("userId") Long userId);

    Club selectById(@Param("id") Long id);

    /** 我管理的社团（一个管理员目前只管一个） */
    Club selectByAdminId(@Param("adminId") Long adminId);

    /** 管理员首页卡片：社团信息 + 成员数 + 待审批数 */
    AdminClubVO selectAdminClub(@Param("adminId") Long adminId);
}
