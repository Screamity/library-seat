package com.library.seat.controller;

import com.library.seat.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("dashboard", dashboardService.build());
        return "admin/dashboard";
    }
}
