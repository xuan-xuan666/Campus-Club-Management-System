package com.work1.backend.service;

import com.work1.backend.common.PageResult;
import com.work1.backend.vo.AdminApplyVO;
import com.work1.backend.vo.AdminClubVO;
import com.work1.backend.vo.MemberVO;

public interface AdminService {

    /** 我社团的申请列表，status 为空默认查 PENDING */
    PageResult<AdminApplyVO> listApplications(String status, Integer page, Integer size);

    /** 同意：改申请状态 + 写入成员表，同一事务 */
    void approve(Long applyId, String remark);

    /** 拒绝：只改申请状态 */
    void reject(Long applyId, String remark);

    /** 我的社团（含成员数、待审批数） */
    AdminClubVO myClub();

    /** 我的社团成员列表，分页 */
    PageResult<MemberVO> members(Integer page, Integer size);
}
