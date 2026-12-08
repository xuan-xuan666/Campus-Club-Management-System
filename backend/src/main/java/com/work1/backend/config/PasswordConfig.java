package com.work1.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 只引入 Spring Security 的密码加密能力，不启用它的过滤器链。
 */
@Configuration
public class PasswordConfig {

    /**
     * BCrypt：自带随机盐，同一个密码每次加密结果都不同，比 MD5 安全得多。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
