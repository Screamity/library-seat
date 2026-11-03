package com.library.seat.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.library.seat.common.BizException;
import com.library.seat.common.Role;
import com.library.seat.common.SessionUser;
import com.library.seat.config.AppProperties;
import com.library.seat.config.LoginAttemptService;
import com.library.seat.dto.RegisterForm;
import com.library.seat.entity.User;
import com.library.seat.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private final UserMapper userMapper;
    private final AppProperties props;
    private final LoginAttemptService attemptService;

    public User login(String studentNo, String password, String sessionId) {
        long locked = attemptService.remainingLockSeconds(sessionId);
        if (locked > 0) {
            if (locked > 60) {
                throw new BizException("登录尝试次数过多，请在 " + ((locked + 59) / 60) + " 分钟后重试");
            }
            throw new BizException("登录尝试次数过多，请稍后再试");
        }
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getStudentNo, studentNo));
        if (user == null || !ENCODER.matches(password, user.getPassword())) {
            attemptService.onFailure(sessionId);
            throw new BizException("学号或密码错误");
        }
        attemptService.onSuccess(sessionId);
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BizException("两次输入的密码不一致");
        }
        String studentNo = form.getStudentNo().trim();
        Long count = userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getStudentNo, studentNo));
        if (count != null && count > 0) {
            throw new BizException("该学号已注册，请直接登录");
        }
        User user = new User();
        user.setStudentNo(studentNo);
        user.setName(form.getName().trim());
        user.setPassword(ENCODER.encode(form.getPassword()));
        user.setRole(Role.STUDENT);
        user.setCreditScore(props.getCredit().getInitial());
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        log.info("学生注册成功：{}（{}）", studentNo, user.getName());
    }

    public SessionUser toSessionUser(User user) {
        return new SessionUser(user.getId(), user.getStudentNo(), user.getName(), user.getRole());
    }
}
