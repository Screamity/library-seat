package com.library.seat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
public class SeatForm {

    @NotNull(message = "请选择所属区域")
    private Long areaId;

    @NotBlank(message = "请输入座位编号")
    @Pattern(regexp = "^[0-9A-Za-z\\-_]{1,20}$", message = "座位编号为 1-20 位字母、数字、- 或 _")
    private String seatNo;
}
