package com.work1.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.work1.backend.common.BizException;
import com.work1.backend.common.PageParams;
import com.work1.backend.common.PageResult;
import com.work1.backend.common.ResultCode;
import com.work1.backend.mapper.ClubMemberMapper;
import com.work1.backend.mapper.NotificationMapper;
import com.work1.backend.mq.NotificationMessage;
import com.work1.backend.mq.NotificationProducer;
import com.work1.backend.service.NotificationService;
import com.work1.backend.util.UserContext;
import com.work1.backend.vo.NotificationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private static final String TYPE_APPROVED = "APPLY_APPROVED";
    private static final String TYPE_REJECTED = "APPLY_REJECTED";
    private static final String TYPE_NEW_APPLY = "NEW_APPLY";
    private static final String TYPE_CLUB_NOTICE = "CLUB_NOTICE";

    private final NotificationMapper notificationMapper;
    private final ClubMemberMapper memberMapper;
    private final NotificationProducer producer;

    @Override
    public PageResult<NotificationVO> list(Boolean unreadOnly, Integer page, Integer size) {
        int pageNum = PageParams.page(page);
        int pageSize = PageParams.size(size);

        PageHelper.startPage(pageNum, pageSize);
        List<NotificationVO> list = notificationMapper.selectByUser(UserContext.getUserId(), unreadOnly);
        PageInfo<NotificationVO> info = new PageInfo<>(list);
        info.getList().forEach(NotificationVO::fillDisplayFields);
        return PageResult.of(info.getList(), info.getTotal(), pageNum, pageSize);
    }

    @Override
    public long unreadCount() {
        return notificationMapper.countUnread(UserContext.getUserId());
    }

    @Override
    public void markRead(Long id) {
        int rows = notificationMapper.markRead(id, UserContext.getUserId());
        if (rows == 0) {
            // 不区分"不存在"和"不是你的"，避免探测别人的通知 id
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "通知不存在或已读");
        }
    }

    @Override
    public void markAllRead() {
        int rows = notificationMapper.markAllRead(UserContext.getUserId());
        log.debug("全部标记已读: userId={}, rows={}", UserContext.getUserId(), rows);
    }

    @Override
    public void notifyApplyResult(Long studentId, boolean approved, String clubName, String remark, Long applyId) {
        String title = approved ? "你已加入" + clubName : "你的入社申请被拒绝";
        String content = approved
                ? (remark == null || remark.isBlank() ? "审批通过，欢迎加入" : "审批通过：" + remark)
                : clubName + (remark == null || remark.isBlank() ? "：很遗憾，你的申请未通过" : "：" + remark);
        send(new NotificationMessage(
                approved ? TYPE_APPROVED : TYPE_REJECTED,
                List.of(studentId), title, content, applyId));
    }

    @Override
    public void notifyNewApply(Long adminId, String studentName, String clubName, Long applyId) {
        send(new NotificationMessage(
                TYPE_NEW_APPLY,
                List.of(adminId),
                "收到新的入社申请",
                studentName + " 申请加入 " + clubName,
                applyId));
    }

    @Override
    public void notifyClubMembers(Long clubId, String clubName, String postTitle, Long postId) {
        List<Long> memberIds = memberMapper.selectUserIdsByClubId(clubId);
        if (memberIds.isEmpty()) {
            return;
        }
        send(new NotificationMessage(
                TYPE_CLUB_NOTICE,
                memberIds,
                clubName + "发布了新公告：" + postTitle,
                postTitle,
                postId));
    }

    /**
     * 统一出口。
     * <p>
     * 通知属于"附加动作"，失败不能影响主业务（审批、发公告），所以这里吞掉异常只打日志。
     * 扩展点：如果要求通知绝对不能丢，应该改成异步 + 重试 + 死信队列，而不是吞异常。
     */
    private void send(NotificationMessage message) {
        try {
            producer.publish(message);
        } catch (Exception e) {
            log.warn("通知发送失败（不影响主业务）: type={}, receivers={}, error={}",
                    message.getType(), message.receiverCount(), e.getMessage());
        }
    }
}
