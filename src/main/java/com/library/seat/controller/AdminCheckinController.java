package com.library.seat.controller;

import com.library.seat.common.BizException;
import com.library.seat.common.SessionUser;
import com.library.seat.common.SessionUtil;
import com.library.seat.service.ReservationService;
import com.library.seat.vo.ReservationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/admin/checkin")
@RequiredArgsConstructor
public class AdminCheckinController {

    private final ReservationService reservationService;

    @GetMapping
    public String page(@RequestParam(required = false) String keyword, Model model) {
        List<ReservationVO> candidates = reservationService.todayReserved(keyword);
        model.addAttribute("candidates", candidates);
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        return "admin/checkin";
    }

    @PostMapping("/{id}")
    public String checkin(@PathVariable Long id,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        SessionUser admin = SessionUtil.getUser(session);
        ReservationVO vo = reservationService.getVO(id);
        try {
            reservationService.checkin(admin.getId(), id, true);
            String message = vo == null ? "核销成功" :
                    "核销成功：" + vo.getUserName() + "（" + vo.getStudentNo() + "）"
                            + vo.getSeatLabel() + " " + vo.getTimeRange();
            redirectAttributes.addFlashAttribute("success", message);
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/checkin";
    }
}
