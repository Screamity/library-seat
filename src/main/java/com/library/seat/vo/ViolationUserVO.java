package com.library.seat.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ViolationUserVO {

    private Long userId;
    private String studentNo;
    private String name;
    private Integer creditScore;
    private LocalDateTime banUntil;
    private Integer violationCount;
    private LocalDateTime lastViolationTime;

    public boolean isBanned() {
        return banUntil != null && banUntil.isAfter(LocalDateTime.now());
    }
}
