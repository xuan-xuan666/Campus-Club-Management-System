package com.work1.backend.service.impl;

import com.work1.backend.common.BizException;
import com.work1.backend.common.ResultCode;
import com.work1.backend.dto.LoginDTO;
import com.work1.backend.entity.User;
import com.work1.backend.mapper.UserMapper;
import com.work1.backend.service.AuthService;
import com.work1.backend.util.JwtUtil;
import com.work1.backend.util.UserContext;
import com.work1.backend.vo.LoginVO;
import com.work1.backend.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    /** 用户名不存在时也跑一次 BCrypt，避免通过响应耗时判断账号是否存在 */
    private final String dummyHash;

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        // 启动时生成一次，保证是合法的 BCrypt 密文，matches() 不会抛异常
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        String username = dto.getUsername().trim();
        User user = userMapper.selectByUsername(username);

        String encoded = (user == null) ? dummyHash : user.getPassword();
        boolean matched = passwordEncoder.matches(dto.getPassword(), encoded);

        // 用户不存在和密码错误必须返回同一句话，否则等于告诉对方"这个账号存在"
        if (user == null || !matched) {
            log.warn("登录失败: username={}", username);
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        log.info("登录成功: id={}, username={}, role={}", user.getId(), user.getUsername(), user.getRole());
        return LoginVO.of(token, jwtUtil.getExpireSeconds(), UserVO.from(user));
    }

    @Override
    public UserVO currentUser() {
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "账号不存在或已被删除，请重新登录");
        }
        return UserVO.from(user);
    }
}
