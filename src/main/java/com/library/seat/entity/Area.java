package com.library.seat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("area")
public class Area {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String floor;

    /** 开放开始整点（含），如 8 */
    private Integer openStart;

    /** 开放结束整点（不含），如 21 */
    private Integer openEnd;

    private LocalDateTime createTime;
}
