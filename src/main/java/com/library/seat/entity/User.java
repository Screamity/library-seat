package com.library.seat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user`")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;

    private String name;

    /** BCrypt 密文 */
    private String password;

    /** STUDENT / ADMIN */
    private String role;

    private Integer creditScore;

    /** 预约封禁截止时间，为空表示正常 */
    private LocalDateTime banUntil;

    private LocalDateTime createTime;
}
