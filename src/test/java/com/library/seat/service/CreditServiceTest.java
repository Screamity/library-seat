package com.library.seat.service;

import com.library.seat.config.AppProperties;
import com.library.seat.entity.CreditLog;
import com.library.seat.entity.User;
import com.library.seat.mapper.CreditLogMapper;
import com.library.seat.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private CreditLogMapper creditLogMapper;

    private CreditService creditService;

    @BeforeEach
    void setUp() {
        AppProperties props = new AppProperties();
        props.getCredit().setMinScore(80);
        props.getCredit().setViolationDeduct(10);
        props.getCredit().setBanDays(3);
        creditService = new CreditService(userMapper, creditLogMapper, props);
    }

    @Test
    void deductBelowThresholdSetsBanAndWritesLog() {
        User user = user(75);
        when(userMapper.selectById(1L)).thenReturn(user);

        creditService.deductForViolation(1L, "预约违约：未在预约时段内签到");

        verify(userMapper).deductCredit(1L, 10);
        verify(userMapper).updateBanUntil(eq(1L), any(LocalDateTime.class));

        ArgumentCaptor<CreditLog> captor = ArgumentCaptor.forClass(CreditLog.class);
        verify(creditLogMapper).insert(captor.capture());
        assertEquals(-10, captor.getValue().getChangeValue());
        assertEquals("预约违约：未在预约时段内签到", captor.getValue().getReason());
        assertTrue(captor.getValue().getCreateTime().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void deductAboveThresholdKeepsBookingAllowed() {
        User user = user(90);
        when(userMapper.selectById(2L)).thenReturn(user);

        creditService.deductForViolation(2L, "预约违约");

        verify(userMapper).deductCredit(2L, 10);
        verify(userMapper, never()).updateBanUntil(any(), any());
        verify(creditLogMapper).insert(any(CreditLog.class));
    }

    private User user(int score) {
        User user = new User();
        user.setCreditScore(score);
        return user;
    }
}
