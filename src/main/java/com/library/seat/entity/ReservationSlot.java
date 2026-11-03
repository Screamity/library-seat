package com.library.seat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 预约时段明细，唯一索引兜底并发防重
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("reservation_slot")
public class ReservationSlot {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;

    private Long userId;

    private Long seatId;

    private LocalDate reserveDate;

    private Integer slotIndex;
}
