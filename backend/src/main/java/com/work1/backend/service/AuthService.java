package com.work1.backend.service;

import com.work1.backend.dto.LoginDTO;
import com.work1.backend.vo.LoginVO;
import com.work1.backend.vo.UserVO;

public interface AuthService {

    /** 登录，成功返回 token 和用户信息 */
    LoginVO login(LoginDTO dto);

    /** 当前登录用户信息（前端刷新页面时校验 token 用） */
    UserVO currentUser();
}
