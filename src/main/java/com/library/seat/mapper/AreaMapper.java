package com.library.seat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.seat.entity.Area;
import com.library.seat.vo.AreaOption;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AreaMapper extends BaseMapper<Area> {

    @Select("SELECT a.id, a.name, a.floor, a.open_start, a.open_end, " +
            "(SELECT COUNT(*) FROM seat s WHERE s.area_id = a.id AND s.status = 1) AS enabled_seats " +
            "FROM area a ORDER BY a.id")
    List<AreaOption> selectOptions();
}
