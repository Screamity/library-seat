package com.library.seat.common;

/**
 * 预约状态流转：RESERVED -> SIGNED / CANCELLED / VIOLATED
 */
public final class ReservationStatus {

    public static final String RESERVED = "RESERVED";
    public static final String SIGNED = "SIGNED";
    public static final String CANCELLED = "CANCELLED";
    public static final String VIOLATED = "VIOLATED";

    private ReservationStatus() {
    }

    public static boolean isActive(String status) {
        return RESERVED.equals(status) || SIGNED.equals(status);
    }
}
