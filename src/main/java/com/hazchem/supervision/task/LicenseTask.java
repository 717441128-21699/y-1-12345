package com.hazchem.supervision.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hazchem.supervision.entity.enterprise.Enterprise;
import com.hazchem.supervision.entity.permit.Permit;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.mapper.enterprise.EnterpriseMapper;
import com.hazchem.supervision.mapper.permit.PermitMapper;
import com.hazchem.supervision.mapper.system.SysUserMapper;
import com.hazchem.supervision.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class LicenseTask {

    private final PermitMapper permitMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final SysUserMapper sysUserMapper;
    private final MessageService messageService;

    private static final int PERMIT_STATUS_VALID = 1;
    private static final int PERMIT_STATUS_EXPIRED = 3;
    private static final int REMIND_DAYS_30 = 30;
    private static final int REMIND_DAYS_7 = 7;

    @Scheduled(cron = "0 0 8 * * ?")
    @Async("taskExecutor")
    public void licenseExpiryReminder() {
        log.info("开始执行许可证有效期提醒定时任务");
        long startTime = System.currentTimeMillis();

        try {
            LocalDate today = LocalDate.now();
            LocalDate date30DaysLater = today.plusDays(REMIND_DAYS_30);
            LocalDate date7DaysLater = today.plusDays(REMIND_DAYS_7);

            int remind30Count = send30DayReminder(today, date30DaysLater, date7DaysLater);

            int remind7Count = send7DayReminder(today, date7DaysLater);

            int expiredCount = expirePermits(today);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("许可证有效期提醒定时任务执行完成，30天提醒：{}个，7天紧急提醒：{}个，过期标记：{}个，耗时：{}ms",
                    remind30Count, remind7Count, expiredCount, costTime);
        } catch (Exception e) {
            log.error("许可证有效期提醒定时任务执行异常", e);
        }
    }

    private int send30DayReminder(LocalDate today, LocalDate date30DaysLater, LocalDate date7DaysLater) {
        LambdaQueryWrapper<Permit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permit::getStatus, PERMIT_STATUS_VALID)
                .gt(Permit::getValidTo, date7DaysLater)
                .le(Permit::getValidTo, date30DaysLater);

        List<Permit> permits = permitMapper.selectList(wrapper);
        if (permits.isEmpty()) {
            log.info("没有30天内到期的许可证");
            return 0;
        }

        log.info("找到 {} 个30天内到期的许可证", permits.size());

        int count = 0;
        for (Permit permit : permits) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(permit.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                long daysUntilExpiry = ChronoUnit.DAYS.between(today, permit.getValidTo());

                String title = "许可证即将到期提醒";
                String content = String.format("企业 %s 的 %s 许可证（证号：%s）将在 %d 天后到期（有效期至：%s），请及时办理续期手续。",
                        enterprise.getName(), permit.getChemicalName(), permit.getPermitNo(), daysUntilExpiry, permit.getValidTo());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("permit", permit.getId(), title, content, receiverIds);

                count++;
                log.info("已发送许可证30天到期提醒，许可证ID：{}，企业：{}", permit.getId(), enterprise.getName());
            } catch (Exception e) {
                log.error("发送许可证30天到期提醒失败，许可证ID：{}", permit.getId(), e);
            }
        }

        return count;
    }

    private int send7DayReminder(LocalDate today, LocalDate date7DaysLater) {
        LambdaQueryWrapper<Permit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permit::getStatus, PERMIT_STATUS_VALID)
                .gt(Permit::getValidTo, today)
                .le(Permit::getValidTo, date7DaysLater);

        List<Permit> permits = permitMapper.selectList(wrapper);
        if (permits.isEmpty()) {
            log.info("没有7天内到期的许可证");
            return 0;
        }

        log.info("找到 {} 个7天内到期的许可证", permits.size());

        int count = 0;
        for (Permit permit : permits) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(permit.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                long daysUntilExpiry = ChronoUnit.DAYS.between(today, permit.getValidTo());

                String title = "【紧急】许可证即将到期提醒";
                String content = String.format("紧急提醒：企业 %s 的 %s 许可证（证号：%s）将在 %d 天后到期（有效期至：%s），请立即办理续期手续，避免影响正常生产经营。",
                        enterprise.getName(), permit.getChemicalName(), permit.getPermitNo(), daysUntilExpiry, permit.getValidTo());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("permit", permit.getId(), title, content, receiverIds);

                count++;
                log.info("已发送许可证7天紧急到期提醒，许可证ID：{}，企业：{}", permit.getId(), enterprise.getName());
            } catch (Exception e) {
                log.error("发送许可证7天紧急到期提醒失败，许可证ID：{}", permit.getId(), e);
            }
        }

        return count;
    }

    private int expirePermits(LocalDate today) {
        LambdaQueryWrapper<Permit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permit::getStatus, PERMIT_STATUS_VALID)
                .lt(Permit::getValidTo, today);

        List<Permit> permits = permitMapper.selectList(wrapper);
        if (permits.isEmpty()) {
            log.info("没有过期的许可证需要处理");
            return 0;
        }

        log.info("找到 {} 个已过期的许可证", permits.size());

        LambdaUpdateWrapper<Permit> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Permit::getStatus, PERMIT_STATUS_VALID)
                .lt(Permit::getValidTo, today)
                .set(Permit::getStatus, PERMIT_STATUS_EXPIRED);

        int count = permitMapper.update(null, updateWrapper);

        for (Permit permit : permits) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(permit.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                String title = "许可证已过期提醒";
                String content = String.format("企业 %s 的 %s 许可证（证号：%s）已过期（有效期至：%s），请立即停止相关生产经营活动并尽快办理续期或重新申请。",
                        enterprise.getName(), permit.getChemicalName(), permit.getPermitNo(), permit.getValidTo());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("permit", permit.getId(), title, content, receiverIds);

                log.info("已发送许可证过期提醒，许可证ID：{}，企业：{}", permit.getId(), enterprise.getName());
            } catch (Exception e) {
                log.error("发送许可证过期提醒失败，许可证ID：{}", permit.getId(), e);
            }
        }

        return count;
    }

    private List<Long> getEnterpriseReceiverIds(Enterprise enterprise) {
        List<Long> receiverIds = new ArrayList<>();

        if (enterprise.getEmergencyManager() != null) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(SysUser::getRealName, enterprise.getEmergencyManager())
                    .eq(SysUser::getStatus, 1)
                    .last("LIMIT 1");
            SysUser user = sysUserMapper.selectOne(userWrapper);
            if (user != null) {
                receiverIds.add(user.getId());
            }
        }

        if (receiverIds.isEmpty() && enterprise.getSafetyManager() != null) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(SysUser::getRealName, enterprise.getSafetyManager())
                    .eq(SysUser::getStatus, 1)
                    .last("LIMIT 1");
            SysUser user = sysUserMapper.selectOne(userWrapper);
            if (user != null) {
                receiverIds.add(user.getId());
            }
        }

        if (receiverIds.isEmpty()) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.inSql(SysUser::getId, "SELECT user_id FROM sys_user_role WHERE role_id IN (2, 3, 4)")
                    .eq(SysUser::getStatus, 1);
            List<SysUser> users = sysUserMapper.selectList(userWrapper);
            for (SysUser user : users) {
                receiverIds.add(user.getId());
            }
        }

        return receiverIds;
    }
}
