package com.work1.backend.service;

import com.work1.backend.common.PageResult;
import com.work1.backend.vo.NotificationVO;

public interface NotificationService {

    PageResult<NotificationVO> list(Boolean unreadOnly, Integer page, Integer size);

    long unreadCount();

    void markRead(Long id);

    void markAllRead();

    // ---------------- 业务侧触发点 ----------------

    /** 审批结果通知申请人 */
    void notifyApplyResult(Long studentId, boolean approved, String clubName, String remark, Long applyId);

    /** 收到新申请通知社团管理员 */
    void notifyNewApply(Long adminId, String studentName, String clubName, Long applyId);

    /** 发布公告通知社团全体成员（批量写入） */
    void notifyClubMembers(Long clubId, String clubName, String postTitle, Long postId);
}
