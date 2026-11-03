package com.library.seat.service;

import com.library.seat.common.ReservationStatus;
import com.library.seat.entity.Reservation;
import com.library.seat.mapper.ReservationMapper;
import com.library.seat.mapper.ReservationSlotMapper;
import com.library.seat.util.TimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ViolationService {

    private final ReservationMapper reservationMapper;
    private final ReservationSlotMapper slotMapper;
    private final CreditService creditService;

    /**
     * 将一条过期未签到的预约标记为违约，并释放时段、扣信用分。
     * 使用条件更新保证并发/重复扫描下只扣一次分。
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean markViolated(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null || !ReservationStatus.RESERVED.equals(reservation.getStatus())) {
            return false;
        }
        LocalDateTime end = TimeUtils.slotEnd(reservation.getReserveDate(), reservation.getEndSlot());
        if (LocalDateTime.now().isBefore(end)) {
            return false;
        }
        int updated = reservationMapper.violate(reservationId);
        if (updated == 0) {
            return false;
        }
        slotMapper.deleteByReservationId(reservationId);
        creditService.deductForViolation(reservation.getUserId(), "预约违约：未在预约时段内签到");
        log.info("违约处理完成：预约 {}，用户 {}，{} {}:00-{}:00",
                reservationId, reservation.getUserId(), reservation.getReserveDate(),
                reservation.getStartSlot(), reservation.getEndSlot());
        return true;
    }
}
