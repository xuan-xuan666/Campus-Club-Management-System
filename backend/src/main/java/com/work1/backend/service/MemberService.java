package com.work1.backend.service;

public interface MemberService {

    /** 学生主动退出社团 */
    void leave(Long clubId);

    /** 管理员移除本社团成员 */
    void removeMember(Long userId);

    /** 把社团管理员转让给本社团的某个成员 */
    void transferAdmin(Long userId);
}
