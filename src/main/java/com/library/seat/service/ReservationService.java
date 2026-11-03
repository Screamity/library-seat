package com.library.seat.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.seat.common.BizException;
import com.library.seat.common.PageResult;
import com.library.seat.common.ReservationStatus;
import com.library.seat.config.AppProperties;
import com.library.seat.dto.ReservationCreateForm;
import com.library.seat.dto.ReservationQuery;
import com.library.seat.entity.Area;
import com.library.seat.entity.Reservation;
import com.library.seat.entity.ReservationSlot;
import com.library.seat.entity.Seat;
import com.library.seat.entity.User;
import com.library.seat.mapper.AreaMapper;
import com.library.seat.mapper.ReservationMapper;
import com.library.seat.mapper.ReservationSlotMapper;
import com.library.seat.mapper.SeatMapper;
import com.library.seat.mapper.UserMapper;
import com.library.seat.util.CheckinCodeUtil;
import com.library.seat.util.TimeUtils;
import com.library.seat.vo.AreaOption;
import com.library.seat.vo.DateOption;
import com.library.seat.vo.ReservationVO;
import com.library.seat.vo.SeatCellVO;
import com.library.seat.vo.SeatGridVO;
import com.library.seat.vo.SeatRowVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final ReservationSlotMapper slotMapper;
    private final SeatMapper seatMapper;
    private final AreaMapper areaMapper;
    private final UserMapper userMapper;
    private final AppProperties props;

    // ------------------------------------------------------------------
    // 座位网格
    // ------------------------------------------------------------------

    public SeatGridVO buildGrid(Long userId, Long areaId, LocalDate date) {
        int advanceDays = props.getReservation().getAdvanceDays();
        LocalDate today = LocalDate.now();
        if (date == null || date.isBefore(today) || date.isAfter(today.plusDays(advanceDays))) {
            date = today;
        }

        SeatGridVO grid = new SeatGridVO();
        grid.setDate(date);
        grid.setDateLabel(TimeUtils.relativeLabel(date) + " " + TimeUtils.monthDay(date));
        grid.setMaxSlots(props.getReservation().getMaxSlots());

        List<DateOption> dates = new ArrayList<>();
        for (int i = 0; i <= advanceDays; i++) {
            LocalDate d = today.plusDays(i);
            dates.add(new DateOption(d, TimeUtils.relativeLabel(d), TimeUtils.monthDay(d), d.equals(date)));
        }
        grid.setDates(dates);

        List<AreaOption> areas = areaMapper.selectOptions();
        grid.setAreas(areas);
        if (areas.isEmpty()) {
            grid.setRows(Collections.<SeatRowVO>emptyList());
            grid.setSlots(Collections.<Integer>emptyList());
            grid.setHasSeats(false);
            return grid;
        }

        AreaOption selected = null;
        for (AreaOption area : areas) {
            if (areaId != null && area.getId().equals(areaId)) {
                selected = area;
                break;
            }
        }
        if (selected == null) {
            selected = areas.get(0);
        }
        for (AreaOption area : areas) {
            area.setSelected(area.getId().equals(selected.getId()));
        }

        grid.setAreaId(selected.getId());
        grid.setAreaName(selected.getName());
        grid.setFloor(selected.getFloor());
        grid.setOpenStart(selected.getOpenStart());
        grid.setOpenEnd(selected.getOpenEnd());

        List<Integer> slots = new ArrayList<>();
        for (int i = selected.getOpenStart(); i < selected.getOpenEnd(); i++) {
            slots.add(i);
        }
        grid.setSlots(slots);

        List<Seat> seats = seatMapper.selectByArea(selected.getId());
        int enabled = 0;
        for (Seat seat : seats) {
            if (seat.getStatus() != null && seat.getStatus() == 1) {
                enabled++;
            }
        }
        grid.setSeatCount(enabled);
        grid.setHasSeats(!seats.isEmpty());

        // 该区域当日的有效占用
        Map<Long, Set<Integer>> occupiedMap = new HashMap<>();
        Map<Long, Set<Integer>> mineMap = new HashMap<>();
        List<ReservationSlot> occupied = slotMapper.selectOccupiedByAreaDate(selected.getId(), date);
        for (ReservationSlot slot : occupied) {
            occupiedMap.computeIfAbsent(slot.getSeatId(), k -> new HashSet<Integer>()).add(slot.getSlotIndex());
            if (userId != null && userId.equals(slot.getUserId())) {
                mineMap.computeIfAbsent(slot.getSeatId(), k -> new HashSet<Integer>()).add(slot.getSlotIndex());
            }
        }

        LocalDateTime now = LocalDateTime.now();
        List<SeatRowVO> rows = new ArrayList<>(seats.size());
        for (Seat seat : seats) {
            SeatRowVO row = new SeatRowVO();
            row.setSeatId(seat.getId());
            row.setSeatNo(seat.getSeatNo());
            boolean disabled = seat.getStatus() == null || seat.getStatus() != 1;
            row.setDisabled(disabled);
            Set<Integer> taken = occupiedMap.getOrDefault(seat.getId(), Collections.<Integer>emptySet());
            Set<Integer> mine = mineMap.getOrDefault(seat.getId(), Collections.<Integer>emptySet());

            List<SeatCellVO> cells = new ArrayList<>(slots.size());
            for (Integer slot : slots) {
                String status;
                String title;
                String range = TimeUtils.slotLabel(slot) + "-" + TimeUtils.slotLabel(slot + 1);
                if (disabled) {
                    status = "DISABLED";
                    title = seat.getSeatNo() + " " + range + " 座位停用";
                } else if (mine.contains(slot)) {
                    status = "MINE";
                    title = seat.getSeatNo() + " " + range + " 我的预约";
                } else if (taken.contains(slot)) {
                    status = "TAKEN";
                    title = seat.getSeatNo() + " " + range + " 已被预约";
                } else if (date.equals(today) && !TimeUtils.slotStart(date, slot).isAfter(now)) {
                    status = "PAST";
                    title = seat.getSeatNo() + " " + range + " 已过时段";
                } else {
                    status = "FREE";
                    title = seat.getSeatNo() + " " + range + " 可预约";
                }
                cells.add(new SeatCellVO(status, slot, title));
            }
            row.setCells(cells);
            rows.add(row);
        }
        grid.setRows(rows);
        return grid;
    }

    // ------------------------------------------------------------------
    // 创建预约
    // ------------------------------------------------------------------

    @Transactional(rollbackFor = Exception.class)
    public Reservation create(Long userId, ReservationCreateForm form) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("登录状态已失效，请重新登录");
        }
        assertNotBanned(user);

        LocalDate today = LocalDate.now();
        LocalDate date = form.getDate();
        int advanceDays = props.getReservation().getAdvanceDays();
        if (date == null || date.isBefore(today) || date.isAfter(today.plusDays(advanceDays))) {
            throw new BizException("仅可预约今天起 " + advanceDays + " 天内的时段");
        }

        Seat seat = seatMapper.selectById(form.getSeatId());
        if (seat == null) {
            throw new BizException("座位不存在，请刷新后重试");
        }
        if (seat.getStatus() == null || seat.getStatus() != 1) {
            throw new BizException("该座位已停用，请选择其他座位");
        }
        Area area = areaMapper.selectById(seat.getAreaId());
        if (area == null) {
            throw new BizException("座位所属区域不存在");
        }

        List<Integer> slotList = parseSlots(form.getSlots());
        int maxSlots = props.getReservation().getMaxSlots();
        if (slotList.size() > maxSlots) {
            throw new BizException("单次最多预约 " + maxSlots + " 个连续时段");
        }
        int startSlot = slotList.get(0);
        int endSlot = slotList.get(slotList.size() - 1) + 1;
        if (startSlot < area.getOpenStart() || endSlot > area.getOpenEnd()) {
            throw new BizException("所选时段超出区域开放时间（" + area.getOpenStart() + ":00-" + area.getOpenEnd() + ":00）");
        }
        for (Integer slot : slotList) {
            if (!TimeUtils.slotStart(date, slot).isAfter(LocalDateTime.now())) {
                throw new BizException("所选时段已开始或已过期，请重新选择");
            }
        }

        if (slotMapper.countSeatConflict(seat.getId(), date, startSlot, endSlot) > 0) {
            throw new BizException("所选时段座位已被预约，请刷新后重新选择");
        }
        if (slotMapper.countUserConflict(userId, date, startSlot, endSlot) > 0) {
            throw new BizException("您当天该时段已有预约，同一时段只能预约一个座位");
        }

        LocalDateTime now = LocalDateTime.now();
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setSeatId(seat.getId());
        reservation.setAreaId(area.getId());
        reservation.setReserveDate(date);
        reservation.setStartSlot(startSlot);
        reservation.setEndSlot(endSlot);
        reservation.setStatus(ReservationStatus.RESERVED);
        reservation.setCheckinCode(CheckinCodeUtil.generate());
        reservation.setCreateTime(now);
        reservation.setUpdateTime(now);
        reservationMapper.insert(reservation);

        List<ReservationSlot> slotEntities = new ArrayList<>(slotList.size());
        for (Integer slot : slotList) {
            slotEntities.add(new ReservationSlot(null, reservation.getId(), userId, seat.getId(), date, slot));
        }
        slotMapper.insertBatch(slotEntities);

        log.info("预约成功：用户 {}，座位 {}，{} {}:00-{}:00，签到码 {}",
                user.getStudentNo(), seat.getSeatNo(), date, startSlot, endSlot, reservation.getCheckinCode());
        return reservation;
    }

    private List<Integer> parseSlots(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new BizException("请选择预约时段");
        }
        TreeSet<Integer> set = new TreeSet<>();
        String[] parts = raw.split(",");
        for (String part : parts) {
            String value = part.trim();
            if (value.isEmpty()) {
                continue;
            }
            int slot;
            try {
                slot = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new BizException("时段参数不合法，请重新选择");
            }
            if (slot < 0 || slot > 23) {
                throw new BizException("时段参数不合法，请重新选择");
            }
            set.add(slot);
        }
        if (set.isEmpty()) {
            throw new BizException("请选择预约时段");
        }
        List<Integer> result = new ArrayList<>(set);
        for (int i = 1; i < result.size(); i++) {
            if (result.get(i) != result.get(i - 1) + 1) {
                throw new BizException("请选择连续的时段");
            }
        }
        return result;
    }

    private void assertNotBanned(User user) {
        LocalDateTime now = LocalDateTime.now();
        if (user.getBanUntil() != null && user.getBanUntil().isAfter(now)) {
            throw new BizException("信用分不足（当前 " + user.getCreditScore() + " 分），预约功能已暂停至 "
                    + TimeUtils.format(user.getBanUntil()));
        }
        if (user.getCreditScore() != null
                && user.getCreditScore() < props.getCredit().getMinScore()
                && user.getBanUntil() == null) {
            throw new BizException("信用分不足（当前 " + user.getCreditScore() + " 分），暂时无法预约");
        }
    }

    // ------------------------------------------------------------------
    // 取消与签到
    // ------------------------------------------------------------------

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BizException("预约不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BizException("无权操作该预约");
        }
        if (!ReservationStatus.RESERVED.equals(reservation.getStatus())) {
            throw new BizException("当前状态为「" + statusText(reservation.getStatus()) + "」，无法取消");
        }
        if (!LocalDateTime.now().isBefore(
                TimeUtils.slotStart(reservation.getReserveDate(), reservation.getStartSlot()))) {
            throw new BizException("预约已开始，无法取消");
        }
        int updated = reservationMapper.cancel(reservationId, LocalDateTime.now());
        if (updated == 0) {
            throw new BizException("预约状态已变更，请刷新后重试");
        }
        slotMapper.deleteByReservationId(reservationId);
        log.info("取消预约：id={}，用户 {}", reservationId, userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void checkin(Long operatorId, Long reservationId, boolean admin) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BizException("预约不存在");
        }
        if (!admin && !reservation.getUserId().equals(operatorId)) {
            throw new BizException("无权操作该预约");
        }
        if (!ReservationStatus.RESERVED.equals(reservation.getStatus())) {
            throw new BizException("当前状态为「" + statusText(reservation.getStatus()) + "」，无法签到");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = TimeUtils.slotStart(reservation.getReserveDate(), reservation.getStartSlot());
        LocalDateTime end = TimeUtils.slotEnd(reservation.getReserveDate(), reservation.getEndSlot());
        if (now.isBefore(start)) {
            throw new BizException("签到尚未开始，请于 " + TimeUtils.format(start) + " 后签到");
        }
        if (!now.isBefore(end)) {
            throw new BizException("预约时段已结束，无法签到");
        }
        int updated = reservationMapper.sign(reservationId, now);
        if (updated == 0) {
            throw new BizException("预约状态已变更，请刷新后重试");
        }
        log.info("签到成功：id={}，操作人 {}，{}", reservationId, operatorId, admin ? "管理员" : "学生");
    }

    private String statusText(String status) {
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

    // ------------------------------------------------------------------
    // 查询
    // ------------------------------------------------------------------

    public PageResult<ReservationVO> listStudent(Long userId, String status, int pageNo, int size) {
        Page<ReservationVO> page = new Page<>(pageNo, size);
        return PageResult.of(reservationMapper.selectStudentPage(page, userId, status));
    }

    public PageResult<ReservationVO> listAdmin(ReservationQuery query) {
        Page<ReservationVO> page = new Page<>(query.safePage(), query.safeSize());
        return PageResult.of(reservationMapper.selectAdminPage(page, query));
    }

    public List<ReservationVO> exportList(ReservationQuery query) {
        return reservationMapper.selectForExport(query);
    }

    public List<ReservationVO> todayReserved(String keyword) {
        String kw = keyword == null ? null : keyword.trim();
        return reservationMapper.selectTodayReserved(kw);
    }

    public ReservationVO getVO(Long id) {
        return reservationMapper.selectVOById(id);
    }

    public Reservation getById(Long id) {
        return reservationMapper.selectById(id);
    }
}
