package com.library.seat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.seat.entity.CreditLog;
import com.library.seat.vo.CreditLogVO;
import com.library.seat.vo.ViolationUserVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CreditLogMapper extends BaseMapper<CreditLog> {

    @Select("SELECT cl.*, u.student_no, u.name AS user_name FROM credit_log cl " +
            "JOIN `user` u ON u.id = cl.user_id ORDER BY cl.create_time DESC LIMIT #{limit}")
    List<CreditLogVO> selectRecent(@Param("limit") int limit);

    @Select("SELECT cl.*, u.student_no, u.name AS user_name FROM credit_log cl " +
            "JOIN `user` u ON u.id = cl.user_id WHERE cl.user_id = #{userId} " +
            "ORDER BY cl.create_time DESC")
    List<CreditLogVO> selectByUser(@Param("userId") Long userId);

    @Select("SELECT cl.*, u.student_no, u.name AS user_name FROM credit_log cl " +
            "JOIN `user` u ON u.id = cl.user_id WHERE cl.change_value < 0 " +
            "ORDER BY cl.create_time DESC LIMIT #{limit}")
    List<CreditLogVO> selectRecentNegative(@Param("limit") int limit);

    @Select("SELECT u.id AS user_id, u.student_no, u.name, u.credit_score, u.ban_until, " +
            "(SELECT COUNT(*) FROM credit_log cl WHERE cl.user_id = u.id AND cl.change_value < 0) AS violation_count, " +
            "(SELECT MAX(cl.create_time) FROM credit_log cl WHERE cl.user_id = u.id AND cl.change_value < 0) AS last_violation_time " +
            "FROM `user` u WHERE u.role = 'STUDENT' AND u.credit_score < #{threshold} " +
            "ORDER BY u.credit_score ASC, u.id ASC")
    List<ViolationUserVO> selectLowCreditUsers(@Param("threshold") int threshold);

    @Select("SELECT COUNT(*) FROM `user` WHERE role = 'STUDENT' AND credit_score < #{threshold}")
    int countLowCreditUsers(@Param("threshold") int threshold);

    @Select("SELECT COUNT(*) FROM credit_log WHERE change_value < 0 AND DATE(create_time) = CURDATE()")
    int countTodayNegative();
}
