package com.library.seat.util;

import java.security.SecureRandom;

public final class CheckinCodeUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CheckinCodeUtil() {
    }

    /** 生成 6 位数字签到码（首位不为 0） */
    public static String generate() {
        return String.valueOf(100000 + RANDOM.nextInt(900000));
    }
}
