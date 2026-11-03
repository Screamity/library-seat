package com.library.seat.service;

import com.library.seat.config.AppProperties;
import com.library.seat.mapper.AreaMapper;
import com.library.seat.mapper.CreditLogMapper;
import com.library.seat.mapper.ReservationMapper;
import com.library.seat.mapper.ReservationSlotMapper;
import com.library.seat.vo.AreaOption;
import com.library.seat.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ReservationMapper reservationMapper;
    private final ReservationSlotMapper slotMapper;
    private final AreaMapper areaMapper;
    private final CreditLogMapper creditLogMapper;
    private final AppProperties props;

    public DashboardVO build() {
        DashboardVO vo = new DashboardVO();
        vo.setTodayReservations(reservationMapper.countTodayActive());
        vo.setCurrentInUse(reservationMapper.countCurrentInUse());
        vo.setTodayViolations(creditLogMapper.countTodayNegative());
        vo.setLowCreditUsers(creditLogMapper.countLowCreditUsers(props.getCredit().getMinScore()));

        List<AreaOption> areas = areaMapper.selectOptions();
        int totalSeats = 0;
        int capacity = 0;
        for (AreaOption area : areas) {
            int seats = area.getEnabledSeats() == null ? 0 : area.getEnabledSeats();
            int slots = area.getOpenEnd() - area.getOpenStart();
            totalSeats += seats;
            capacity += seats * Math.max(slots, 0);
        }
        vo.setTotalSeats(totalSeats);

        int occupied = slotMapper.countTodayOccupied();
        vo.setUsedSlots(occupied);
        vo.setCapacitySlots(capacity);
        int percent = capacity <= 0 ? 0 : Math.round(occupied * 100f / capacity);
        vo.setOccupancyPercent(Math.max(0, Math.min(100, percent)));

        vo.setRecentReservations(reservationMapper.selectRecent(6));
        return vo;
    }
}
