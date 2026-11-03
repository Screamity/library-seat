package com.library.seat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.seat.entity.Seat;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SeatMapper extends BaseMapper<Seat> {

    @Select("SELECT * FROM seat WHERE area_id = #{areaId} ORDER BY seat_no")
    List<Seat> selectByArea(@Param("areaId") Long areaId);

    @Select("SELECT COUNT(*) FROM seat WHERE area_id = #{areaId}")
    int countByArea(@Param("areaId") Long areaId);
}
