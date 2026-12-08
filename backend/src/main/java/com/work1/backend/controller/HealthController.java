package com.work1.backend.controller;

import com.work1.backend.common.R;
import com.work1.backend.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 地基自检接口（阶段 0~2 的验收用，业务开发中可保留）。
 * <p>
 * 一句话验证三件事：Web 能通、Druid 能连库、MyBatis 能查数据。
 * 该路径已在 WebMvcConfig 中放行，不需要 token。
 */
@Slf4j
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final UserMapper userMapper;

    @GetMapping
    public R<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        try {
            data.put("userCount", userMapper.countAll());
            data.put("db", "UP");
        } catch (Exception e) {
            log.error("健康检查：数据库不可用", e);
            data.put("db", "DOWN");
            data.put("error", e.getMessage());
        }
        data.put("time", LocalDateTime.now());
        return R.ok(data);
    }
}
