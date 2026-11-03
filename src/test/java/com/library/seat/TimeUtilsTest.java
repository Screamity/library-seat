package com.library.seat;

import com.library.seat.util.TimeUtils;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeUtilsTest {

    private final LocalDate date = LocalDate.of(2026, 11, 3);

    @Test
    void slotStartIsWholeHour() {
        assertEquals(LocalDateTime.of(2026, 11, 3, 9, 0), TimeUtils.slotStart(date, 9));
    }

    @Test
    void slotEndSupportsMidnight() {
        assertEquals(LocalDateTime.of(2026, 11, 4, 0, 0), TimeUtils.slotEnd(date, 24));
        assertEquals(LocalDateTime.of(2026, 11, 3, 21, 0), TimeUtils.slotEnd(date, 21));
    }

    @Test
    void rangeLabelPadsHours() {
        assertEquals("08:00 - 10:00", TimeUtils.rangeLabel(8, 10));
        assertEquals("21:00 - 24:00", TimeUtils.rangeLabel(21, 24));
    }

    @Test
    void relativeLabelHandlesNearbyDays() {
        LocalDate today = LocalDate.now();
        assertEquals("今天", TimeUtils.relativeLabel(today));
        assertEquals("明天", TimeUtils.relativeLabel(today.plusDays(1)));
        assertEquals("后天", TimeUtils.relativeLabel(today.plusDays(2)));
    }

    @Test
    void monthDayFormat() {
        assertEquals("11-03", TimeUtils.monthDay(date));
    }
}
