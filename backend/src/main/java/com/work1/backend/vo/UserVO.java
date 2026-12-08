package com.work1.backend.vo;

import com.work1.backend.entity.User;
import lombok.Data;

/**
 * 返回给前端的用户信息。刻意不包含 password 字段，
 * 即使实体上忘了加 @JsonIgnore 也不会泄露。
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String realName;
    private String role;
    private String phone;

    public static UserVO from(User user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setPhone(user.getPhone());
        return vo;
    }
}
