package com.library.seat.vo;

import com.library.seat.common.ReservationStatus;
import com.library.seat.util.TimeUtils;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationVO {

    private Long id;
    private Long userId;
    private String studentNo;
    private String userName;
    private Long areaId;
    private String areaName;
    private Long seatId;
    private String seatNo;
    private LocalDate reserveDate;
    private Integer startSlot;
    private Integer endSlot;
    private String status;
    private String checkinCode;
    private LocalDateTime createTime;
    private LocalDateTime signTime;
    private LocalDateTime cancelTime;

    public String getTimeRange() {
        return TimeUtils.rangeLabel(startSlot, endSlot);
    }

    public String getReserveDateText() {
        return TimeUtils.relativeLabel(reserveDate) + " " + TimeUtils.monthDay(reserveDate);
    }

    public String getStatusText() {
        if (ReservationStatus.RESERVED.equals(status)) {
            return "已预约";
        }
        if (ReservationStatus.SIGNED.equals(status)) {
            return "已签到";
        }
        if (ReservationStatus.CANCELLED.equals(status)) {
            return "已取消";
        }
        if (ReservationStatus.VIOLATED.equals(status)) {
            return "已违约";
        }
        return status;
    }

    public String getStatusClass() {
        return status == null ? "" : status.toLowerCase();
    }

    public String getSeatLabel() {
        String area = areaName == null ? "" : areaName;
        return area + " · " + seatNo;
    }

    public boolean isCanCancel() {
        if (!ReservationStatus.RESERVED.equals(status)) {
            return false;
        }
        return LocalDateTime.now().isBefore(TimeUtils.slotStart(reserveDate, startSlot));
    }

    public boolean isCanCheckin() {
        if (!ReservationStatus.RESERVED.equals(status)) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(TimeUtils.slotStart(reserveDate, startSlot))
                && now.isBefore(TimeUtils.slotEnd(reserveDate, endSlot));
    }

    /** 管理员核销页展示的窗口状态 */
    public String getCheckinWindowText() {
        if (!ReservationStatus.RESERVED.equals(status)) {
            return getStatusText();
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(TimeUtils.slotStart(reserveDate, startSlot))) {
            return "未到签到时间";
        }
        if (!now.isBefore(TimeUtils.slotEnd(reserveDate, endSlot))) {
            return "已过签到时间";
        }
        return "签到窗口内";
    }

    public String getCreateTimeText() {
        return TimeUtils.format(createTime);
    }

    public String getSignTimeText() {
        return TimeUtils.format(signTime);
    }
}
