package com.library.seat.service;

import com.library.seat.config.AppProperties;
import com.library.seat.entity.CreditLog;
import com.library.seat.entity.User;
import com.library.seat.mapper.CreditLogMapper;
import com.library.seat.mapper.UserMapper;
import com.library.seat.vo.CreditLogVO;
import com.library.seat.vo.ViolationUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditService {

    private final UserMapper userMapper;
    private final CreditLogMapper creditLogMapper;
    private final AppProperties props;

    /**
     * 违约扣分：扣分后低于阈值则设置封禁截止时间，并写入信用日志
     */
    @Transactional(rollbackFor = Exception.class)
    public void deductForViolation(Long userId, String reason) {
        int deduct = props.getCredit().getViolationDeduct();
        userMapper.deductCredit(userId, deduct);
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        int score = user.getCreditScore() == null ? 0 : user.getCreditScore();
        if (score < props.getCredit().getMinScore()) {
            LocalDateTime banUntil = LocalDateTime.now().plusDays(props.getCredit().getBanDays());
            userMapper.updateBanUntil(userId, banUntil);
            log.warn("用户 {} 信用分降至 {}，预约功能封禁至 {}", userId, score, banUntil);
        }
        CreditLog creditLog = new CreditLog();
        creditLog.setUserId(userId);
        creditLog.setChangeValue(-deduct);
        creditLog.setReason(reason);
        creditLog.setCreateTime(LocalDateTime.now());
        creditLogMapper.insert(creditLog);
        log.info("信用分扣减：用户 {}，-{}，当前 {} 分", userId, deduct, score);
    }

    public User getUser(Long userId) {
        return userMapper.selectById(userId);
    }

    public List<CreditLogVO> logsForUser(Long userId) {
        return creditLogMapper.selectByUser(userId);
    }

    public List<CreditLogVO> recentNegativeLogs(int limit) {
        return creditLogMapper.selectRecentNegative(limit);
    }

    public List<ViolationUserVO> lowCreditUsers() {
        return creditLogMapper.selectLowCreditUsers(props.getCredit().getMinScore());
    }

    public int minScore() {
        return props.getCredit().getMinScore();
    }

    public int banDays() {
        return props.getCredit().getBanDays();
    }

    public int violationDeduct() {
        return props.getCredit().getViolationDeduct();
    }
}
