package com.library.seat.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 时段与日期工具
 */
public final class TimeUtils {

    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter TIME_LABEL = DateTimeFormatter.ofPattern("HH:mm");

    private TimeUtils() {
    }

    /** 时段开始时间（整点） */
    public static LocalDateTime slotStart(LocalDate date, int slot) {
        return LocalDateTime.of(date, LocalTime.of(slot, 0));
    }

    /**
     * 时段结束时间（整点，不含）。支持 endSlot = 24 表示次日 00:00
     */
    public static LocalDateTime slotEnd(LocalDate date, int endSlot) {
        if (endSlot >= 24) {
            return LocalDateTime.of(date.plusDays(1), LocalTime.MIDNIGHT);
        }
        return LocalDateTime.of(date, LocalTime.of(endSlot, 0));
    }

    public static String slotLabel(int slot) {
        return String.format("%02d:00", slot);
    }

    public static String rangeLabel(int startSlot, int endSlot) {
        return slotLabel(startSlot) + " - " + slotLabel(endSlot);
    }

    public static String format(LocalDateTime time) {
        return time == null ? "" : time.format(DATE_TIME);
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE);
    }

    /** 相对日期标签：今天 / 明天 / 后天 / 周X */
    public static String relativeLabel(LocalDate date) {
        LocalDate today = LocalDate.now();
        long diff = date.toEpochDay() - today.toEpochDay();
        if (diff == 0) {
            return "今天";
        }
        if (diff == 1) {
            return "明天";
        }
        if (diff == 2) {
            return "后天";
        }
        String[] weeks = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        return weeks[date.getDayOfWeek().getValue() - 1];
    }

    public static String monthDay(LocalDate date) {
        return String.format("%02d-%02d", date.getMonthValue(), date.getDayOfMonth());
    }
}
