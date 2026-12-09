package com.work1.backend.mapper;

import com.work1.backend.entity.ClubPost;
import com.work1.backend.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClubPostMapper {

    /** 某社团的公告（含发布者姓名、社团名），按时间倒序 */
    List<PostVO> selectByClubId(@Param("clubId") Long clubId);

    PostVO selectById(@Param("id") Long id);

    int insert(ClubPost post);

    int deleteById(@Param("id") Long id);
}
