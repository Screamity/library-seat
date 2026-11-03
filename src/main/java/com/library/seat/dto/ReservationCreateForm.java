package com.library.seat.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class ReservationCreateForm {

    @NotNull(message = "请选择座位")
    private Long seatId;

    @NotNull(message = "请选择日期")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    /** 逗号分隔的整点时段，如 9,10,11 */
    @NotBlank(message = "请选择时段")
    private String slots;
}
