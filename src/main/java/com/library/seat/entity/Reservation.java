package com.library.seat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("reservation")
public class Reservation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long seatId;

    private Long areaId;

    private LocalDate reserveDate;

    private Integer startSlot;

    /** 结束整点（不含） */
    private Integer endSlot;

    /** RESERVED / SIGNED / CANCELLED / VIOLATED */
    private String status;

    private String checkinCode;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime signTime;

    private LocalDateTime cancelTime;
}
