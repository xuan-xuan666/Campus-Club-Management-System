package com.work1.backend.mapper;

import com.work1.backend.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    User selectById(@Param("id") Long id);

    User selectByUsername(@Param("username") String username);

    int countAll();

    int countByUsername(@Param("username") String username);

    /** 新建用户（创建社团时顺带创建管理员账号），回填自增 id */
    int insert(User user);

    /** 转让管理员时变更角色 */
    int updateRole(@Param("userId") Long userId, @Param("role") String role);
}
