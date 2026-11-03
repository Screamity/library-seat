package com.library.seat.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class AreaForm {

    private Long id;

    @NotBlank(message = "请输入区域名称")
    @Size(max = 50, message = "名称不能超过 50 个字符")
    private String name;

    @Size(max = 20, message = "楼层不能超过 20 个字符")
    private String floor;

    @NotNull(message = "请选择开放开始时间")
    @Min(value = 0, message = "开放开始时间不合法")
    @Max(value = 23, message = "开放开始时间不合法")
    private Integer openStart;

    @NotNull(message = "请选择开放结束时间")
    @Min(value = 1, message = "开放结束时间不合法")
    @Max(value = 24, message = "开放结束时间不合法")
    private Integer openEnd;
}
