package com.library.seat.controller;

import com.library.seat.common.SessionUser;
import com.library.seat.common.SessionUtil;
import com.library.seat.entity.User;
import com.library.seat.service.CreditService;
import com.library.seat.service.ReservationService;
import com.library.seat.vo.SeatGridVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentHomeController {

    private final ReservationService reservationService;
    private final CreditService creditService;

    @GetMapping("/home")
    public String home(@RequestParam(required = false) Long areaId,
                       @RequestParam(required = false) String date,
                       HttpSession session,
                       Model model) {
        SessionUser sessionUser = SessionUtil.getUser(session);
        LocalDate localDate = null;
        if (date != null && !date.trim().isEmpty()) {
            try {
                localDate = LocalDate.parse(date.trim());
            } catch (DateTimeParseException ignored) {
                localDate = null;
            }
        }
        SeatGridVO grid = reservationService.buildGrid(sessionUser.getId(), areaId, localDate);
        User user = creditService.getUser(sessionUser.getId());
        boolean banned = user.getBanUntil() != null && user.getBanUntil().isAfter(java.time.LocalDateTime.now());
        model.addAttribute("grid", grid);
        model.addAttribute("user", user);
        model.addAttribute("banned", banned);
        return "student/home";
    }
}
