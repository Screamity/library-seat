package com.library.seat.controller;

import com.library.seat.service.CreditService;
import com.library.seat.vo.CreditLogVO;
import com.library.seat.vo.ViolationUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/violations")
@RequiredArgsConstructor
public class AdminViolationController {

    private final CreditService creditService;

    @GetMapping
    public String list(Model model) {
        List<ViolationUserVO> users = creditService.lowCreditUsers();
        List<CreditLogVO> logs = creditService.recentNegativeLogs(50);
        model.addAttribute("users", users);
        model.addAttribute("logs", logs);
        model.addAttribute("threshold", creditService.minScore());
        model.addAttribute("banDays", creditService.banDays());
        model.addAttribute("deduct", creditService.violationDeduct());
        return "admin/violations";
    }
}
