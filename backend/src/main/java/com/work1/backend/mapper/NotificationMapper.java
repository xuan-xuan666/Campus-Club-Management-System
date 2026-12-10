package com.work1.backend.mapper;

import com.work1.backend.entity.Notification;
import com.work1.backend.vo.NotificationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper {

    /**
     * 批量插入。一条 SQL 插 N 行（INSERT ... VALUES (...),(...)），
     * 不要在外面循环调用单条 insert，否则人数一多就是 N 次数据库往返。
     */
    int batchInsert(@Param("list") List<Notification> list);

    List<NotificationVO> selectByUser(@Param("userId") Long userId,
                                      @Param("unreadOnly") Boolean unreadOnly);

    int countUnread(@Param("userId") Long userId);

    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    int markAllRead(@Param("userId") Long userId);
}
