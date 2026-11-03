package com.library.seat.controller;

import com.library.seat.common.SessionUser;
import com.library.seat.common.SessionUtil;
import com.library.seat.entity.User;
import com.library.seat.service.CreditService;
import com.library.seat.vo.CreditLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/student/credit")
@RequiredArgsConstructor
public class StudentCreditController {

    private final CreditService creditService;

    @GetMapping
    public String credit(HttpSession session, Model model) {
        SessionUser sessionUser = SessionUtil.getUser(session);
        User user = creditService.getUser(sessionUser.getId());
        List<CreditLogVO> logs = creditService.logsForUser(sessionUser.getId());
        boolean banned = user.getBanUntil() != null && user.getBanUntil().isAfter(java.time.LocalDateTime.now());
        model.addAttribute("user", user);
        model.addAttribute("logs", logs);
        model.addAttribute("banned", banned);
        model.addAttribute("minScore", creditService.minScore());
        model.addAttribute("banDays", creditService.banDays());
        model.addAttribute("deduct", creditService.violationDeduct());
        return "student/credit";
    }
}
