package com.library.seat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.seat.entity.ReservationSlot;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationSlotMapper extends BaseMapper<ReservationSlot> {

    int insertBatch(@Param("list") List<ReservationSlot> list);

    int deleteByReservationId(@Param("reservationId") Long reservationId);

    List<ReservationSlot> selectOccupiedByAreaDate(@Param("areaId") Long areaId,
                                                   @Param("date") LocalDate date);

    int countSeatConflict(@Param("seatId") Long seatId,
                          @Param("date") LocalDate date,
                          @Param("startSlot") int startSlot,
                          @Param("endSlot") int endSlot);

    int countUserConflict(@Param("userId") Long userId,
                          @Param("date") LocalDate date,
                          @Param("startSlot") int startSlot,
                          @Param("endSlot") int endSlot);

    int countTodayOccupied();
}
