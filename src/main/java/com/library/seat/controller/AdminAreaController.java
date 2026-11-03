package com.library.seat.controller;

import com.library.seat.common.BizException;
import com.library.seat.dto.AreaForm;
import com.library.seat.entity.Area;
import com.library.seat.service.AreaService;
import com.library.seat.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/areas")
@RequiredArgsConstructor
public class AdminAreaController {

    private final AreaService areaService;
    private final SeatService seatService;

    @GetMapping
    public String list(Model model) {
        List<Area> areas = areaService.listAll();
        Map<Long, Long> seatCounts = new HashMap<>();
        for (Area area : areas) {
            seatCounts.put(area.getId(), seatService.countByArea(area.getId()));
        }
        model.addAttribute("areas", areas);
        model.addAttribute("seatCounts", seatCounts);
        model.addAttribute("form", new AreaForm());
        return "admin/areas";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") AreaForm form,
                       BindingResult binding,
                       RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/areas";
        }
        try {
            boolean create = form.getId() == null;
            areaService.save(form);
            redirectAttributes.addFlashAttribute("success", create ? "区域创建成功" : "区域修改成功");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/areas";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            areaService.delete(id);
            redirectAttributes.addFlashAttribute("success", "区域已删除");
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/areas";
    }
}
