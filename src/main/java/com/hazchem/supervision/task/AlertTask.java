package com.hazchem.supervision.task;

import com.hazchem.supervision.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertTask {

    private final AlertService alertService;

    @Scheduled(fixedRate = 60000)
    @Async("taskExecutor")
    public void autoUpgradeAlerts() {
        log.info("开始执行告警升级定时任务");
        long startTime = System.currentTimeMillis();

        try {
            alertService.autoUpgradeAlerts();
            long costTime = System.currentTimeMillis() - startTime;
            log.info("告警升级定时任务执行完成，耗时：{}ms", costTime);
        } catch (Exception e) {
            log.error("告警升级定时任务执行异常", e);
        }
    }
}
