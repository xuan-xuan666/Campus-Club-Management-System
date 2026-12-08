package com.work1.backend.mapper;

import com.work1.backend.vo.MemberVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClubMemberMapper {

    /** 是否已是成员（返回 0/1） */
    int exists(@Param("clubId") Long clubId, @Param("userId") Long userId);

    int insert(@Param("clubId") Long clubId,
               @Param("userId") Long userId,
               @Param("role") String role);

    /** 社团成员列表，管理员排在前面 */
    List<MemberVO> selectByClubId(@Param("clubId") Long clubId);
}
