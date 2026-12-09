package com.work1.backend.util;

import com.work1.backend.common.BizException;
import com.work1.backend.common.ResultCode;

/**
 * 当前登录用户上下文（ThreadLocal）。
 * <p>
 * 由 AuthInterceptor 在请求进入时写入、在请求结束时清理；
 * Service / Controller 里通过 {@link #getUserId()} 拿当前用户，不用一层层传参。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public record LoginUser(Long userId, String role) {
    }

    public static void set(Long userId, String role) {
        HOLDER.set(new LoginUser(userId, role));
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    /** 取当前用户 id，未登录直接抛 401（防止漏配拦截器的接口被当成匿名访问） */
    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return user.userId();
    }

    public static String getRole() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return user.role();
    }

    public static boolean isClubAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && "CLUB_ADMIN".equals(user.role());
    }

    public static boolean isSuperAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && "SUPER_ADMIN".equals(user.role());
    }

    public static boolean isStudent() {
        LoginUser user = HOLDER.get();
        return user != null && "STUDENT".equals(user.role());
    }

    /** 必须在 afterCompletion 里调用，否则 Tomcat 线程复用会串用户 */
    public static void clear() {
        HOLDER.remove();
    }
}
