package com.work1.backend.service;

import com.work1.backend.dto.ApplyDTO;
import com.work1.backend.vo.ApplyVO;

import java.util.List;

public interface ApplyService {

    /** 提交加入申请，返回申请 id */
    Long apply(Long clubId, ApplyDTO dto);

    /** 我的申请记录 */
    List<ApplyVO> listMyApplications();

    /** 撤回申请（仅待审批可撤） */
    void cancel(Long applyId);
}
