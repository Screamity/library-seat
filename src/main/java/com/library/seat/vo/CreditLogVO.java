package com.library.seat.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreditLogVO {

    private Long id;
    private Long userId;
    private String studentNo;
    private String userName;
    private Integer changeValue;
    private String reason;
    private LocalDateTime createTime;

    public String getChangeText() {
        if (changeValue == null) {
            return "";
        }
        return changeValue > 0 ? "+" + changeValue : String.valueOf(changeValue);
    }
}
