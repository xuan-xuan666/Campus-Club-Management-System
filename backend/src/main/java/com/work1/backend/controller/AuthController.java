package com.work1.backend.controller;

import com.work1.backend.common.R;
import com.work1.backend.dto.LoginDTO;
import com.work1.backend.service.AuthService;
import com.work1.backend.vo.LoginVO;
import com.work1.backend.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 登录：唯一免 token 的业务接口 */
    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return R.ok("登录成功", authService.login(dto));
    }

    /** 当前登录用户，前端刷新页面后用它校验 token 是否还有效 */
    @GetMapping("/me")
    public R<UserVO> me() {
        return R.ok(authService.currentUser());
    }
}
