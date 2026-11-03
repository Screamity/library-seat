package com.library.seat.controller;

import com.library.seat.common.PageResult;
import com.library.seat.common.ReservationStatus;
import com.library.seat.dto.ReservationQuery;
import com.library.seat.service.AreaService;
import com.library.seat.service.ReservationService;
import com.library.seat.util.ExcelUtil;
import com.library.seat.vo.ReservationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin/reservations")
@RequiredArgsConstructor
@Slf4j
public class AdminReservationController {

    private final ReservationService reservationService;
    private final AreaService areaService;

    @GetMapping
    public String list(@ModelAttribute("q") ReservationQuery query, Model model) {
        PageResult<ReservationVO> page = reservationService.listAdmin(query);
        model.addAttribute("page", page);
        model.addAttribute("areas", areaService.listOptions());
        model.addAttribute("statuses", statuses());
        return "admin/reservations";
    }

    @GetMapping("/export")
    @ResponseBody
    public void export(@ModelAttribute("q") ReservationQuery query, HttpServletResponse response) throws IOException {
        List<ReservationVO> list = reservationService.exportList(query);
        String filename = "预约记录_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".xlsx";
        String encoded = URLEncoder.encode(filename, "UTF-8").replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment; filename=reservations.xlsx; filename*=UTF-8''" + encoded);
        ExcelUtil.writeReservations(list, response.getOutputStream());
        log.info("导出预约记录 {} 条", list.size());
    }

    private List<String[]> statuses() {
        return Arrays.asList(
                new String[]{ReservationStatus.RESERVED, "已预约"},
                new String[]{ReservationStatus.SIGNED, "已签到"},
                new String[]{ReservationStatus.CANCELLED, "已取消"},
                new String[]{ReservationStatus.VIOLATED, "已违约"}
        );
    }
}
