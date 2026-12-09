package com.work1.backend.service;

import com.work1.backend.common.PageResult;
import com.work1.backend.dto.ClubCreateDTO;
import com.work1.backend.dto.ClubUpdateDTO;
import com.work1.backend.vo.SuperClubVO;

public interface SuperService {

    /** 全部社团（含停用），分页 */
    PageResult<SuperClubVO> listClubs(String keyword, Integer page, Integer size);

    /** 创建社团 + 创建管理员账号（同一事务），返回新社团 id */
    Long createClub(ClubCreateDTO dto);

    /** 修改社团基本信息 */
    void updateClub(Long clubId, ClubUpdateDTO dto);

    /** 启用/停用 */
    void updateStatus(Long clubId, Integer status);
}
