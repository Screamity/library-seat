package com.library.seat.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.library.seat.common.BizException;
import com.library.seat.dto.AreaForm;
import com.library.seat.entity.Area;
import com.library.seat.entity.Reservation;
import com.library.seat.entity.Seat;
import com.library.seat.mapper.AreaMapper;
import com.library.seat.mapper.ReservationMapper;
import com.library.seat.mapper.SeatMapper;
import com.library.seat.vo.AreaOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AreaService {

    private final AreaMapper areaMapper;
    private final SeatMapper seatMapper;
    private final ReservationMapper reservationMapper;

    public List<Area> listAll() {
        return areaMapper.selectList(Wrappers.<Area>lambdaQuery().orderByAsc(Area::getId));
    }

    public List<AreaOption> listOptions() {
        return areaMapper.selectOptions();
    }

    public Area getById(Long id) {
        return areaMapper.selectById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(AreaForm form) {
        if (form.getOpenStart() >= form.getOpenEnd()) {
            throw new BizException("开放结束时间必须晚于开始时间");
        }
        if (form.getOpenEnd() - form.getOpenStart() > 18) {
            throw new BizException("单日开放时段不能超过 18 小时");
        }
        Area area;
        if (form.getId() == null) {
            area = new Area();
            area.setCreateTime(LocalDateTime.now());
        } else {
            area = areaMapper.selectById(form.getId());
            if (area == null) {
                throw new BizException("区域不存在或已被删除");
            }
        }
        area.setName(form.getName().trim());
        area.setFloor(form.getFloor() == null ? null : form.getFloor().trim());
        area.setOpenStart(form.getOpenStart());
        area.setOpenEnd(form.getOpenEnd());
        if (form.getId() == null) {
            areaMapper.insert(area);
            log.info("新增区域：{}（{}:00-{}:00）", area.getName(), area.getOpenStart(), area.getOpenEnd());
        } else {
            areaMapper.updateById(area);
            log.info("修改区域：{}", area.getName());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BizException("区域不存在或已被删除");
        }
        Long seatCount = seatMapper.selectCount(Wrappers.<Seat>lambdaQuery().eq(Seat::getAreaId, id));
        if (seatCount != null && seatCount > 0) {
            throw new BizException("该区域下还有 " + seatCount + " 个座位，请先删除座位");
        }
        Long reservationCount = reservationMapper.selectCount(
                Wrappers.<Reservation>lambdaQuery().eq(Reservation::getAreaId, id));
        if (reservationCount != null && reservationCount > 0) {
            throw new BizException("该区域存在历史预约记录，无法删除");
        }
        areaMapper.deleteById(id);
        log.info("删除区域：{}", area.getName());
    }
}
