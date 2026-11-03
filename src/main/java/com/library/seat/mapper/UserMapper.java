package com.library.seat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.seat.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface UserMapper extends BaseMapper<User> {

    @Update("UPDATE `user` SET credit_score = GREATEST(credit_score - #{deduct}, 0) WHERE id = #{id}")
    int deductCredit(@Param("id") Long id, @Param("deduct") int deduct);

    @Update("UPDATE `user` SET ban_until = #{banUntil} WHERE id = #{id}")
    int updateBanUntil(@Param("id") Long id, @Param("banUntil") java.time.LocalDateTime banUntil);
}
