package com.library.seat.vo;

import lombok.Data;

import java.util.List;

@Data
public class DashboardVO {

    private int todayReservations;
    private int currentInUse;
    private int totalSeats;
    private int usedSlots;
    private int capacitySlots;
    private int occupancyPercent;
    private int todayViolations;
    private int lowCreditUsers;
    private List<ReservationVO> recentReservations;
}
