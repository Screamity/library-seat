package com.library.seat.vo;

import lombok.Data;

@Data
public class AreaOption {

    private Long id;
    private String name;
    private String floor;
    private Integer openStart;
    private Integer openEnd;
    private Integer enabledSeats;
    private boolean selected;

    public String getHoursLabel() {
        return String.format("%02d:00 - %02d:00", openStart, openEnd);
    }
}
