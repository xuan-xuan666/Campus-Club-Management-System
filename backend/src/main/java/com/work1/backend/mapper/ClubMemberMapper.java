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

    /** 成员在该社团里的角色：ADMIN / MEMBER，不是成员返回 null */
    String selectRole(@Param("clubId") Long clubId, @Param("userId") Long userId);

    int delete(@Param("clubId") Long clubId, @Param("userId") Long userId);

    int updateRole(@Param("clubId") Long clubId,
                   @Param("userId") Long userId,
                   @Param("role") String role);

    /** 社团全体成员 id，用于发公告时批量通知 */
    List<Long> selectUserIdsByClubId(@Param("clubId") Long clubId);
}
