package com.library.seat.vo;

import lombok.Data;

import java.util.List;

@Data
public class SeatRowVO {

    private Long seatId;
    private String seatNo;
    private boolean disabled;
    private List<SeatCellVO> cells;
}
