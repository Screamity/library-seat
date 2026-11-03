package com.library.seat.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DateOption {

    private LocalDate date;
    private String label;
    private String dayLabel;
    private boolean selected;
}
