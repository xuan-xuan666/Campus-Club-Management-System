package com.work1.backend.vo;

import lombok.Data;

/**
 * 登录成功返回。
 */
@Data
public class LoginVO {

    /** JWT，前端放 Authorization: Bearer &lt;token&gt; */
    private String token;

    private String tokenType = "Bearer";

    /** 有效期（秒） */
    private long expiresIn;

    private UserVO user;

    public static LoginVO of(String token, long expiresIn, UserVO user) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(expiresIn);
        vo.setUser(user);
        return vo;
    }
}
