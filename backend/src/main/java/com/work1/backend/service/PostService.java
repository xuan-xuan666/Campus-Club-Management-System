package com.work1.backend.service;

import com.work1.backend.common.PageResult;
import com.work1.backend.dto.PostCreateDTO;
import com.work1.backend.vo.PostVO;

public interface PostService {

    /** 某社团的公告，所有登录用户可见，分页 */
    PageResult<PostVO> listByClub(Long clubId, Integer page, Integer size);

    /** 我社团的公告（管理员管理用），分页 */
    PageResult<PostVO> listMyClubPosts(Integer page, Integer size);

    /** 发布公告，返回公告 id */
    Long create(PostCreateDTO dto);

    /** 删除公告（只能删自己社团的） */
    void delete(Long postId);
}
