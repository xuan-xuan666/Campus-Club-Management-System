package com.work1.backend.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.work1.backend.common.R;
import com.work1.backend.common.ResultCode;
import com.work1.backend.util.JwtUtil;
import com.work1.backend.util.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 登录 & 角色校验拦截器。
 * <p>
 * 1. 校验 Authorization: Bearer &lt;token&gt;，解析出 userId / role 放进 UserContext；
 * 2. 对 /api/admin/** 额外要求角色为 CLUB_ADMIN；
 * 3. 请求结束时清理 ThreadLocal。
 * <p>
 * 注意：这里只校验"是不是社团管理员"，具体"是不是这个社团的管理员"
 * 必须由 Service 层再校验一次，否则 A 社团管理员能审批 B 社团的申请。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";
    private static final String ADMIN_PREFIX = "/api/admin/";
    private static final String SUPER_PREFIX = "/api/super/";
    private static final String ROLE_CLUB_ADMIN = "CLUB_ADMIN";
    private static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 跨域预检直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String header = request.getHeader(HEADER);
        if (!StringUtils.hasText(header) || !header.startsWith(PREFIX)) {
            writeError(response, ResultCode.UNAUTHORIZED.getCode(), "请先登录");
            return false;
        }

        String token = header.substring(PREFIX.length()).trim();
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (ExpiredJwtException e) {
            writeError(response, ResultCode.UNAUTHORIZED.getCode(), "登录已过期，请重新登录");
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            writeError(response, ResultCode.UNAUTHORIZED.getCode(), "登录状态无效，请重新登录");
            return false;
        }

        Long userId = jwtUtil.getUserId(claims);
        String role = jwtUtil.getRole(claims);
        UserContext.set(userId, role);

        // 角色粗粒度校验
        String uri = request.getRequestURI();
        if (uri.startsWith(ADMIN_PREFIX) && !ROLE_CLUB_ADMIN.equals(role)) {
            writeError(response, ResultCode.FORBIDDEN.getCode(), "只有社团管理员可以执行该操作");
            return false;
        }
        if (uri.startsWith(SUPER_PREFIX) && !ROLE_SUPER_ADMIN.equals(role)) {
            writeError(response, ResultCode.FORBIDDEN.getCode(), "只有超级管理员可以执行该操作");
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 必须清理：线程池复用会导致下一个请求读到上一个用户
        UserContext.clear();
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, message)));
    }
}
