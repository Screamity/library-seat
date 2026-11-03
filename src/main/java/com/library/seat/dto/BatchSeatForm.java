package com.library.seat.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
public class BatchSeatForm {

    @NotNull(message = "请选择所属区域")
    private Long areaId;

    @Pattern(regexp = "^[0-9A-Za-z\\-]{0,10}$", message = "前缀为 0-10 位字母或数字")
    private String prefix;

    @NotNull(message = "请输入起始编号")
    @Min(value = 1, message = "起始编号需大于 0")
    @Max(value = 9999, message = "编号过大")
    private Integer startNo;

    @NotNull(message = "请输入结束编号")
    @Min(value = 1, message = "结束编号需大于 0")
    @Max(value = 9999, message = "编号过大")
    private Integer endNo;

    /** 数字补零位数，如 2 -> A01 */
    @NotNull(message = "请选择编号位数")
    @Min(value = 1, message = "位数不合法")
    @Max(value = 4, message = "位数不合法")
    private Integer padding;
}
