package com.library.seat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.seat.dto.ReservationQuery;
import com.library.seat.entity.Reservation;
import com.library.seat.vo.ReservationVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationMapper extends BaseMapper<Reservation> {

    ReservationVO selectVOById(@Param("id") Long id);

    IPage<ReservationVO> selectStudentPage(Page<ReservationVO> page,
                                           @Param("userId") Long userId,
                                           @Param("status") String status);

    IPage<ReservationVO> selectAdminPage(Page<ReservationVO> page,
                                         @Param("q") ReservationQuery query);

    List<ReservationVO> selectForExport(@Param("q") ReservationQuery query);

    List<ReservationVO> selectTodayReserved(@Param("keyword") String keyword);

    List<Reservation> selectExpiredReserved();

    int cancel(@Param("id") Long id, @Param("time") LocalDateTime time);

    int sign(@Param("id") Long id, @Param("time") LocalDateTime time);

    int violate(@Param("id") Long id);

    int countTodayActive();

    int countCurrentInUse();

    List<ReservationVO> selectRecent(@Param("limit") int limit);
}
