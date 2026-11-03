package com.library.seat.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatCellVO {

    /** FREE / TAKEN / MINE / PAST / DISABLED */
    private String status;

    private int slot;

    private String title;

    public String getCssClass() {
        return "cell-" + status.toLowerCase();
    }
}
