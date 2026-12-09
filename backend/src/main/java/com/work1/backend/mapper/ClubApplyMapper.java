package com.work1.backend.mapper;

import com.work1.backend.entity.ClubApply;
import com.work1.backend.vo.AdminApplyVO;
import com.work1.backend.vo.ApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClubApplyMapper {

    /** 按 (社团, 学生) 查唯一那条申请记录 */
    ClubApply selectByClubAndUser(@Param("clubId") Long clubId, @Param("userId") Long userId);

    ClubApply selectById(@Param("id") Long id);

    /**
     * 审批前锁行：SELECT ... FOR UPDATE。
     * 必须在事务里调用，作用是让并发审批同一个申请时串行执行。
     */
    ClubApply selectByIdForUpdate(@Param("id") Long id);

    List<ApplyVO> selectMyApplications(@Param("userId") Long userId);

    /** 管理员查看自己社团的申请，status 为空则查全部 */
    List<AdminApplyVO> selectByAdmin(@Param("adminId") Long adminId, @Param("status") String status);

    int insert(ClubApply apply);

    /** 被拒绝/已撤回后重新申请：把原记录改回 PENDING，不新增行 */
    int resubmit(@Param("id") Long id, @Param("reason") String reason);

    /** 撤回：带 status = 'PENDING' 条件，天然防并发重复撤回 */
    int cancel(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 审批：必须带 status = 'PENDING' 条件。
     * 返回 0 表示已经被处理过（并发/重复提交），业务层据此拒绝。
     */
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("handlerId") Long handlerId,
                     @Param("remark") String remark);

    /** 退出/被移出社团：把该学生对某社团已完成（APPROVED）的申请置为 CANCELLED */
    int cancelByClubAndUser(@Param("clubId") Long clubId, @Param("userId") Long userId);
}
