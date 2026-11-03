package com.library.seat.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.library.seat.common.BizException;
import com.library.seat.dto.BatchSeatForm;
import com.library.seat.dto.SeatForm;
import com.library.seat.entity.Area;
import com.library.seat.entity.Reservation;
import com.library.seat.entity.Seat;
import com.library.seat.mapper.AreaMapper;
import com.library.seat.mapper.ReservationMapper;
import com.library.seat.mapper.SeatMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatService {

    private final SeatMapper seatMapper;
    private final AreaMapper areaMapper;
    private final ReservationMapper reservationMapper;

    public List<Seat> listByArea(Long areaId) {
        return seatMapper.selectByArea(areaId);
    }

    public Seat getById(Long seatId) {
        return seatMapper.selectById(seatId);
    }

    public long countByArea(Long areaId) {
        return seatMapper.countByArea(areaId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SeatForm form) {
        requireArea(form.getAreaId());
        String seatNo = form.getSeatNo().trim().toUpperCase();
        Long count = seatMapper.selectCount(Wrappers.<Seat>lambdaQuery()
                .eq(Seat::getAreaId, form.getAreaId())
                .eq(Seat::getSeatNo, seatNo));
        if (count != null && count > 0) {
            throw new BizException("该区域已存在座位 " + seatNo);
        }
        Seat seat = new Seat();
        seat.setAreaId(form.getAreaId());
        seat.setSeatNo(seatNo);
        seat.setStatus(1);
        seat.setCreateTime(LocalDateTime.now());
        seatMapper.insert(seat);
        log.info("新增座位：区域 {} / {}", form.getAreaId(), seatNo);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchCreate(BatchSeatForm form) {
        requireArea(form.getAreaId());
        if (form.getStartNo() > form.getEndNo()) {
            throw new BizException("起始编号不能大于结束编号");
        }
        int total = form.getEndNo() - form.getStartNo() + 1;
        if (total > 200) {
            throw new BizException("单次最多批量生成 200 个座位");
        }
        String prefix = form.getPrefix() == null ? "" : form.getPrefix().trim().toUpperCase();
        List<Seat> existing = seatMapper.selectByArea(form.getAreaId());
        Set<String> used = new HashSet<>();
        for (Seat seat : existing) {
            used.add(seat.getSeatNo());
        }
        List<Seat> toInsert = new ArrayList<>();
        for (int i = form.getStartNo(); i <= form.getEndNo(); i++) {
            String seatNo = prefix + String.format("%0" + form.getPadding() + "d", i);
            if (used.contains(seatNo)) {
                continue;
            }
            used.add(seatNo);
            Seat seat = new Seat();
            seat.setAreaId(form.getAreaId());
            seat.setSeatNo(seatNo);
            seat.setStatus(1);
            seat.setCreateTime(LocalDateTime.now());
            toInsert.add(seat);
        }
        for (Seat seat : toInsert) {
            seatMapper.insert(seat);
        }
        log.info("批量生成座位：区域 {}，前缀 {}，{}-{}，新增 {} 个",
                form.getAreaId(), prefix, form.getStartNo(), form.getEndNo(), toInsert.size());
        return toInsert.size();
    }

    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long seatId) {
        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            throw new BizException("座位不存在");
        }
        seat.setStatus(seat.getStatus() != null && seat.getStatus() == 1 ? 0 : 1);
        seatMapper.updateById(seat);
        log.info("座位 {} 状态变更为 {}", seat.getSeatNo(), seat.getStatus() == 1 ? "可用" : "停用");
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long seatId) {
        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            throw new BizException("座位不存在");
        }
        Long count = reservationMapper.selectCount(
                Wrappers.<Reservation>lambdaQuery().eq(Reservation::getSeatId, seatId));
        if (count != null && count > 0) {
            throw new BizException("该座位已有预约记录，建议停用而不是删除");
        }
        seatMapper.deleteById(seatId);
        log.info("删除座位：{}", seat.getSeatNo());
    }

    private void requireArea(Long areaId) {
        Area area = areaMapper.selectById(areaId);
        if (area == null) {
            throw new BizException("区域不存在");
        }
    }
}
