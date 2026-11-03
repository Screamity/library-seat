package com.library.seat.controller;

import com.library.seat.common.BizException;
import com.library.seat.dto.BatchSeatForm;
import com.library.seat.dto.SeatForm;
import com.library.seat.entity.Seat;
import com.library.seat.service.SeatService;
import com.library.seat.vo.AreaOption;
import com.library.seat.service.AreaService;
import lombok.RequiredArgsConstructor;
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

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/admin/seats")
@RequiredArgsConstructor
public class AdminSeatController {

    private final SeatService seatService;
    private final AreaService areaService;

    @GetMapping
    public String list(@RequestParam(required = false) Long areaId, Model model) {
        List<AreaOption> areas = areaService.listOptions();
        if (areaId == null && !areas.isEmpty()) {
            areaId = areas.get(0).getId();
        }
        List<Seat> seats = areaId == null ? Collections.<Seat>emptyList() : seatService.listByArea(areaId);
        long enabledCount = 0;
        String areaName = "";
        for (Seat seat : seats) {
            if (seat.getStatus() != null && seat.getStatus() == 1) {
                enabledCount++;
            }
        }
        for (AreaOption area : areas) {
            if (area.getId().equals(areaId)) {
                areaName = area.getName();
                break;
            }
        }
        model.addAttribute("areas", areas);
        model.addAttribute("areaId", areaId);
        model.addAttribute("areaName", areaName);
        model.addAttribute("seats", seats);
        model.addAttribute("enabledCount", enabledCount);
        if (!model.containsAttribute("seatForm")) {
            model.addAttribute("seatForm", new SeatForm());
        }
        if (!model.containsAttribute("batchForm")) {
            model.addAttribute("batchForm", new BatchSeatForm());
        }
        return "admin/seats";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("seatForm") SeatForm form,
                      BindingResult binding,
                      RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/seats?areaId=" + form.getAreaId();
        }
        try {
            seatService.add(form);
            redirectAttributes.addFlashAttribute("success", "座位 " + form.getSeatNo().toUpperCase() + " 已添加");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/seats?areaId=" + form.getAreaId();
    }

    @PostMapping("/batch")
    public String batch(@Valid @ModelAttribute("batchForm") BatchSeatForm form,
                        BindingResult binding,
                        RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/seats?areaId=" + form.getAreaId();
        }
        try {
            int count = seatService.batchCreate(form);
            redirectAttributes.addFlashAttribute("success",
                    count > 0 ? "批量生成完成，新增 " + count + " 个座位" : "没有新增座位（编号均已存在）");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/seats?areaId=" + form.getAreaId();
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Seat seat = seatService.getById(id);
        Long areaId = seat == null ? null : seat.getAreaId();
        try {
            seatService.toggleStatus(id);
            redirectAttributes.addFlashAttribute("success", "座位状态已更新");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/seats" + (areaId == null ? "" : "?areaId=" + areaId);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Seat seat = seatService.getById(id);
        Long areaId = seat == null ? null : seat.getAreaId();
        try {
            seatService.delete(id);
            redirectAttributes.addFlashAttribute("success", "座位已删除");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/seats" + (areaId == null ? "" : "?areaId=" + areaId);
    }
}
