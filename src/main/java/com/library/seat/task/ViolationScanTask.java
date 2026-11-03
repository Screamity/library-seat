package com.library.seat.task;

import com.library.seat.entity.Reservation;
import com.library.seat.mapper.ReservationMapper;
import com.library.seat.service.ViolationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 违约扫描：每小时整点执行一次，应用启动完成后再补扫一次
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ViolationScanTask {

    private final ReservationMapper reservationMapper;
    private final ViolationService violationService;

    @Scheduled(cron = "0 0 * * * *")
    public void hourlyScan() {
        scan("定时扫描");
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        scan("启动补扫");
    }

    private void scan(String source) {
        List<Reservation> expired = reservationMapper.selectExpiredReserved();
        if (expired.isEmpty()) {
            return;
        }
        int count = 0;
        for (Reservation reservation : expired) {
            try {
                if (violationService.markViolated(reservation.getId())) {
                    count++;
                }
            } catch (Exception e) {
                log.error("处理违约记录 {} 失败", reservation.getId(), e);
            }
        }
        if (count > 0) {
            log.info("{}完成：处理 {} 条过期未签到预约", source, count);
        }
    }
}
