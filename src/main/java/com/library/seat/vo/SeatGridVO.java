package com.library.seat.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SeatGridVO {

    private Long areaId;
    private String areaName;
    private String floor;
    private Integer openStart;
    private Integer openEnd;
    private LocalDate date;
    private String dateLabel;
    private int seatCount;
    private int maxSlots;
    private boolean hasSeats;

    private List<AreaOption> areas;
    private List<DateOption> dates;
    private List<Integer> slots;
    private List<SeatRowVO> rows;

    public String getHoursLabel() {
        if (openStart == null || openEnd == null) {
            return "";
        }
        return String.format("%02d:00 - %02d:00", openStart, openEnd);
    }
}
