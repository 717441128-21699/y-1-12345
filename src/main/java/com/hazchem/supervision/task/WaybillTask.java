package com.hazchem.supervision.task;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hazchem.supervision.entity.alert.Alert;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.entity.transport.Waybill;
import com.hazchem.supervision.mapper.alert.AlertMapper;
import com.hazchem.supervision.mapper.system.SysUserMapper;
import com.hazchem.supervision.mapper.transport.WaybillMapper;
import com.hazchem.supervision.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WaybillTask {

    private final WaybillMapper waybillMapper;
    private final AlertMapper alertMapper;
    private final SysUserMapper sysUserMapper;
    private final MessageService messageService;

    private static final int WAYBILL_STATUS_TRANSPORTING = 2;
    private static final int WAYBILL_STATUS_ABNORMAL = 4;
    private static final int ABNORMAL_FLAG_YES = 1;
    private static final int ALERT_TYPE_OTHER = 7;
    private static final int ALERT_LEVEL_SERIOUS = 3;
    private static final int SOURCE_TYPE_WAYBILL = 4;
    private static final int ALERT_STATUS_PENDING = 0;
    private static final int OVERDUE_HOURS = 2;

    @Scheduled(fixedRate = 3600000)
    @Async("taskExecutor")
    public void waybillTimeoutCheck() {
        log.info("开始执行运单超时提醒定时任务");
        long startTime = System.currentTimeMillis();

        try {
            LocalDateTime thresholdTime = LocalDateTime.now().minus(OVERDUE_HOURS, ChronoUnit.HOURS);

            LambdaQueryWrapper<Waybill> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Waybill::getStatus, WAYBILL_STATUS_TRANSPORTING)
                    .isNotNull(Waybill::getEstimatedArrivalTime)
                    .lt(Waybill::getEstimatedArrivalTime, thresholdTime)
                    .eq(Waybill::getAbnormalFlag, 0);

            List<Waybill> overdueWaybills = waybillMapper.selectList(wrapper);
            if (overdueWaybills.isEmpty()) {
                log.info("没有超时的运单");
                return;
            }

            log.info("找到 {} 个超时的运单", overdueWaybills.size());

            int count = 0;
            for (Waybill waybill : overdueWaybills) {
                try {
                    LambdaUpdateWrapper<Waybill> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Waybill::getId, waybill.getId())
                            .set(Waybill::getAbnormalFlag, ABNORMAL_FLAG_YES)
                            .set(Waybill::getAbnormalReason, "运单超时未到达")
                            .set(Waybill::getStatus, WAYBILL_STATUS_ABNORMAL)
                            .set(Waybill::getUpdateTime, LocalDateTime.now());
                    waybillMapper.update(null, updateWrapper);

                    Alert alert = createTimeoutAlert(waybill);
                    alertMapper.insert(alert);

                    sendTimeoutNotification(waybill, alert);

                    count++;
                    log.info("已处理运单超时，运单ID：{}，运单号：{}，告警ID：{}", waybill.getId(), waybill.getWaybillNo(), alert.getId());
                } catch (Exception e) {
                    log.error("处理运单超时失败，运单ID：{}", waybill.getId(), e);
                }
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.info("运单超时提醒定时任务执行完成，共处理 {} 个超时运单，耗时：{}ms", count, costTime);
        } catch (Exception e) {
            log.error("运单超时提醒定时任务执行异常", e);
        }
    }

    private Alert createTimeoutAlert(Waybill waybill) {
        Alert alert = new Alert();
        alert.setAlertNo("ALT" + IdUtil.getSnowflakeNextIdStr());
        alert.setAlertType(ALERT_TYPE_OTHER);
        alert.setAlertLevel(ALERT_LEVEL_SERIOUS);
        alert.setSourceType(SOURCE_TYPE_WAYBILL);
        alert.setSourceId(waybill.getId());
        alert.setTitle("运单超时未到达告警");
        alert.setContent(String.format("运单 %s（化学品：%s，车牌号：%s，驾驶员：%s）预计到达时间为 %s，已超过 %d 小时未到达，请及时关注。",
                waybill.getWaybillNo(), waybill.getChemicalName(), waybill.getPlateNo(),
                waybill.getDriverName(), waybill.getEstimatedArrivalTime(), OVERDUE_HOURS));
        alert.setVehicleId(waybill.getVehicleId());
        alert.setPlateNo(waybill.getPlateNo());
        alert.setWaybillId(waybill.getId());
        alert.setEnterpriseId(waybill.getEnterpriseId());
        alert.setLongitude(waybill.getDestLongitude());
        alert.setLatitude(waybill.getDestLatitude());
        alert.setLocationDesc(waybill.getDestinationAddress());
        alert.setHappenedTime(waybill.getEstimatedArrivalTime());
        alert.setStatus(ALERT_STATUS_PENDING);
        alert.setUpgradeCount(0);
        alert.setDeadlineTime(LocalDateTime.now().plusMinutes(30));
        alert.setCreateTime(LocalDateTime.now());
        alert.setUpdateTime(LocalDateTime.now());
        return alert;
    }

    private void sendTimeoutNotification(Waybill waybill, Alert alert) {
        List<Long> receiverIds = getAdminReceiverIds();

        if (receiverIds.isEmpty()) {
            log.warn("没有找到管理员用户，跳过运单超时通知");
            return;
        }

        String title = "运单超时告警";
        String content = String.format("运单 %s（化学品：%s，车牌号：%s）已超时 %d 小时未到达，请及时处理。",
                waybill.getWaybillNo(), waybill.getChemicalName(), waybill.getPlateNo(), OVERDUE_HOURS);

        try {
            messageService.pushByBusinessType("waybill_timeout", alert.getId(), title, content, receiverIds);
            log.info("运单超时通知已发送，接收人数：{}", receiverIds.size());
        } catch (Exception e) {
            log.error("发送运单超时通知失败", e);
        }
    }

    private List<Long> getAdminReceiverIds() {
        List<Long> receiverIds = new ArrayList<>();

        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.inSql(SysUser::getId, "SELECT user_id FROM sys_user_role WHERE role_id IN (1, 2, 6)")
                .eq(SysUser::getStatus, 1);
        List<SysUser> users = sysUserMapper.selectList(userWrapper);
        for (SysUser user : users) {
            receiverIds.add(user.getId());
        }

        return receiverIds;
    }
}
