package com.library.seat.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 登录后放入 Session 的轻量用户信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String studentNo;
    private String name;
    private String role;

    public boolean isAdmin() {
        return Role.ADMIN.equals(role);
    }
}
