package com.library.seat.controller;

import com.library.seat.common.BizException;
import com.library.seat.common.PageResult;
import com.library.seat.common.ReservationStatus;
import com.library.seat.common.SessionUser;
import com.library.seat.common.SessionUtil;
import com.library.seat.dto.ReservationCreateForm;
import com.library.seat.entity.Reservation;
import com.library.seat.entity.User;
import com.library.seat.service.CreditService;
import com.library.seat.service.ReservationService;
import com.library.seat.vo.ReservationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@Controller
@RequestMapping("/student/reservations")
@RequiredArgsConstructor
public class StudentReservationController {

    private final ReservationService reservationService;
    private final CreditService creditService;

    @GetMapping
    public String list(@RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(required = false) Long highlight,
                       HttpSession session,
                       Model model) {
        SessionUser sessionUser = SessionUtil.getUser(session);
        if (status != null && !isValidStatus(status)) {
            status = null;
        }
        PageResult<ReservationVO> result = reservationService.listStudent(
                sessionUser.getId(), status, Math.max(page, 1), 10);
        User user = creditService.getUser(sessionUser.getId());
        boolean banned = user.getBanUntil() != null && user.getBanUntil().isAfter(java.time.LocalDateTime.now());
        model.addAttribute("page", result);
        model.addAttribute("status", status);
        model.addAttribute("highlight", highlight);
        model.addAttribute("user", user);
        model.addAttribute("banned", banned);
        model.addAttribute("minScore", creditService.minScore());
        return "student/reservations";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("form") ReservationCreateForm form,
                         BindingResult binding,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        SessionUser sessionUser = SessionUtil.getUser(session);
        String back = form.getDate() == null
                ? "redirect:/student/home"
                : "redirect:/student/home?date=" + form.getDate();
        if (binding.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            return back;
        }
        try {
            Reservation reservation = reservationService.create(sessionUser.getId(), form);
            redirectAttributes.addFlashAttribute("success",
                    "预约成功，签到码 " + reservation.getCheckinCode() + "，请按时签到");
            return "redirect:/student/reservations?highlight=" + reservation.getId();
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return back;
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "该时段刚刚被其他同学预约，请重新选择");
            return back;
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        SessionUser sessionUser = SessionUtil.getUser(session);
        try {
            reservationService.cancel(sessionUser.getId(), id);
            redirectAttributes.addFlashAttribute("success", "预约已取消，时段已释放");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/reservations";
    }

    @PostMapping("/{id}/checkin")
    public String checkin(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        SessionUser sessionUser = SessionUtil.getUser(session);
        try {
            reservationService.checkin(sessionUser.getId(), id, false);
            redirectAttributes.addFlashAttribute("success", "签到成功，祝你学习愉快");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/reservations";
    }

    private boolean isValidStatus(String status) {
        return ReservationStatus.RESERVED.equals(status)
                || ReservationStatus.SIGNED.equals(status)
                || ReservationStatus.CANCELLED.equals(status)
                || ReservationStatus.VIOLATED.equals(status);
    }
}
