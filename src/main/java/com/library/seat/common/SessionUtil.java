package com.library.seat.common;

import javax.servlet.http.HttpSession;

public final class SessionUtil {

    public static final String LOGIN_USER = "loginUser";

    private SessionUtil() {
    }

    public static SessionUser getUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(LOGIN_USER);
        return obj instanceof SessionUser ? (SessionUser) obj : null;
    }
}
