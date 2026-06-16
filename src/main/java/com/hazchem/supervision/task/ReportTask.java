package com.hazchem.supervision.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hazchem.supervision.entity.alert.Alert;
import com.hazchem.supervision.entity.disposal.DisposalRecord;
import com.hazchem.supervision.entity.enterprise.Enterprise;
import com.hazchem.supervision.entity.permit.Permit;
import com.hazchem.supervision.entity.report.DailyReport;
import com.hazchem.supervision.entity.report.PhaseStat;
import com.hazchem.supervision.entity.report.RegionStat;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.entity.transport.Waybill;
import com.hazchem.supervision.mapper.alert.AlertMapper;
import com.hazchem.supervision.mapper.disposal.DisposalRecordMapper;
import com.hazchem.supervision.mapper.enterprise.EnterpriseMapper;
import com.hazchem.supervision.mapper.permit.PermitMapper;
import com.hazchem.supervision.mapper.report.DailyReportMapper;
import com.hazchem.supervision.mapper.report.PhaseStatMapper;
import com.hazchem.supervision.mapper.report.RegionStatMapper;
import com.hazchem.supervision.mapper.system.SysUserMapper;
import com.hazchem.supervision.mapper.transport.WaybillMapper;
import com.hazchem.supervision.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportTask {

    private final DailyReportMapper dailyReportMapper;
    private final RegionStatMapper regionStatMapper;
    private final PhaseStatMapper phaseStatMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final PermitMapper permitMapper;
    private final WaybillMapper waybillMapper;
    private final AlertMapper alertMapper;
    private final DisposalRecordMapper disposalRecordMapper;
    private final SysUserMapper sysUserMapper;
    private final MessageService messageService;

    private static final int PERMIT_STATUS_VALID = 1;
    private static final int ALERT_STATUS_HANDLED = 2;
    private static final int ALERT_LEVEL_SERIOUS = 3;
    private static final int ALERT_LEVEL_CRITICAL = 4;
    private static final int ENTERPRISE_TYPE_PRODUCER = 1;
    private static final int ENTERPRISE_TYPE_STORAGE = 2;
    private static final int ENTERPRISE_TYPE_TRANSPORTER = 3;
    private static final int ENTERPRISE_TYPE_CONSUMER = 4;
    private static final int ENTERPRISE_TYPE_DISPOSAL = 5;

    @Scheduled(cron = "0 0 2 * * ?")
    @Async("taskExecutor")
    public void generateDailyReport() {
        log.info("开始执行日报生成定时任务");
        long startTime = System.currentTimeMillis();

        try {
            LocalDate reportDate = LocalDate.now().minusDays(1);
            LocalDateTime startOfDay = reportDate.atStartOfDay();
            LocalDateTime endOfDay = reportDate.atTime(LocalTime.MAX);

            LambdaQueryWrapper<DailyReport> existWrapper = new LambdaQueryWrapper<>();
            existWrapper.eq(DailyReport::getReportDate, reportDate);
            DailyReport existReport = dailyReportMapper.selectOne(existWrapper);
            if (existReport != null) {
                log.info("{} 的日报已存在，跳过生成", reportDate);
                return;
            }

            DailyReport dailyReport = buildDailyReport(reportDate, startOfDay, endOfDay);
            dailyReportMapper.insert(dailyReport);

            generateRegionStats(reportDate, startOfDay, endOfDay);

            generatePhaseStats(reportDate, startOfDay, endOfDay);

            sendReportNotification(reportDate, dailyReport);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("日报生成定时任务执行完成，报告日期：{}，耗时：{}ms", reportDate, costTime);
        } catch (Exception e) {
            log.error("日报生成定时任务执行异常", e);
        }
    }

    private DailyReport buildDailyReport(LocalDate reportDate, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        DailyReport report = new DailyReport();
        report.setReportDate(reportDate);

        LambdaQueryWrapper<Enterprise> entWrapper = new LambdaQueryWrapper<>();
        entWrapper.le(Enterprise::getCreateTime, endOfDay);
        Integer totalEnterprises = Math.toIntExact(enterpriseMapper.selectCount(entWrapper));
        report.setTotalEnterprises(totalEnterprises);

        LambdaQueryWrapper<Permit> permitWrapper = new LambdaQueryWrapper<>();
        permitWrapper.eq(Permit::getStatus, PERMIT_STATUS_VALID)
                .le(Permit::getValidFrom, reportDate)
                .ge(Permit::getValidTo, reportDate);
        Integer totalPermits = Math.toIntExact(permitMapper.selectCount(permitWrapper));
        report.setTotalPermits(totalPermits);

        LambdaQueryWrapper<Permit> newPermitWrapper = new LambdaQueryWrapper<>();
        newPermitWrapper.ge(Permit::getIssueDate, reportDate)
                .lt(Permit::getIssueDate, reportDate.plusDays(1));
        Integer newPermits = Math.toIntExact(permitMapper.selectCount(newPermitWrapper));
        report.setNewPermits(newPermits);

        LambdaQueryWrapper<Waybill> waybillWrapper = new LambdaQueryWrapper<>();
        waybillWrapper.le(Waybill::getCreateTime, endOfDay);
        Integer totalWaybills = Math.toIntExact(waybillMapper.selectCount(waybillWrapper));
        report.setTotalWaybills(totalWaybills);

        LambdaQueryWrapper<Waybill> newWaybillWrapper = new LambdaQueryWrapper<>();
        newWaybillWrapper.ge(Waybill::getCreateTime, startOfDay)
                .le(Waybill::getCreateTime, endOfDay);
        Integer newWaybills = Math.toIntExact(waybillMapper.selectCount(newWaybillWrapper));
        report.setNewWaybills(newWaybills);

        List<Waybill> newWaybillList = waybillMapper.selectList(newWaybillWrapper);
        BigDecimal transportQuantity = BigDecimal.ZERO;
        for (Waybill waybill : newWaybillList) {
            if (waybill.getChemicalQuantity() != null) {
                transportQuantity = transportQuantity.add(waybill.getChemicalQuantity());
            }
        }
        report.setTransportQuantity(transportQuantity);

        LambdaQueryWrapper<Alert> alertWrapper = new LambdaQueryWrapper<>();
        alertWrapper.ge(Alert::getCreateTime, startOfDay)
                .le(Alert::getCreateTime, endOfDay);
        Integer totalAlerts = Math.toIntExact(alertMapper.selectCount(alertWrapper));
        report.setTotalAlerts(totalAlerts);

        LambdaQueryWrapper<Alert> handledAlertWrapper = new LambdaQueryWrapper<>();
        handledAlertWrapper.ge(Alert::getHandleTime, startOfDay)
                .le(Alert::getHandleTime, endOfDay)
                .eq(Alert::getStatus, ALERT_STATUS_HANDLED);
        Integer handledAlerts = Math.toIntExact(alertMapper.selectCount(handledAlertWrapper));
        report.setHandledAlerts(handledAlerts);

        List<Alert> handledAlertList = alertMapper.selectList(handledAlertWrapper);
        BigDecimal totalResponseTime = BigDecimal.ZERO;
        int validResponseCount = 0;
        for (Alert alert : handledAlertList) {
            if (alert.getHappenedTime() != null && alert.getHandleTime() != null) {
                long minutes = java.time.Duration.between(alert.getHappenedTime(), alert.getHandleTime()).toMinutes();
                totalResponseTime = totalResponseTime.add(BigDecimal.valueOf(minutes));
                validResponseCount++;
            }
        }
        if (validResponseCount > 0) {
            BigDecimal avgResponseTime = totalResponseTime.divide(BigDecimal.valueOf(validResponseCount), 2, RoundingMode.HALF_UP);
            report.setAlertResponseAvgTime(avgResponseTime);
        } else {
            report.setAlertResponseAvgTime(BigDecimal.ZERO);
        }

        LambdaQueryWrapper<Alert> seriousAlertWrapper = new LambdaQueryWrapper<>();
        seriousAlertWrapper.ge(Alert::getCreateTime, startOfDay)
                .le(Alert::getCreateTime, endOfDay)
                .and(w -> w.eq(Alert::getAlertLevel, ALERT_LEVEL_SERIOUS).or().eq(Alert::getAlertLevel, ALERT_LEVEL_CRITICAL));
        Integer seriousAlerts = Math.toIntExact(alertMapper.selectCount(seriousAlertWrapper));
        report.setSeriousAlerts(seriousAlerts);

        LambdaQueryWrapper<DisposalRecord> disposalWrapper = new LambdaQueryWrapper<>();
        disposalWrapper.ge(DisposalRecord::getDisposalStartTime, startOfDay)
                .le(DisposalRecord::getDisposalStartTime, endOfDay);
        Integer totalDisposals = Math.toIntExact(disposalMapper.selectCount(disposalWrapper));
        report.setTotalDisposals(totalDisposals);

        List<DisposalRecord> disposalList = disposalRecordMapper.selectList(disposalWrapper);
        BigDecimal disposalQuantity = BigDecimal.ZERO;
        for (DisposalRecord record : disposalList) {
            if (record.getQuantity() != null) {
                disposalQuantity = disposalQuantity.add(record.getQuantity());
            }
        }
        report.setDisposalQuantity(disposalQuantity);

        BigDecimal complianceRate = BigDecimal.valueOf(100);
        if (totalAlerts > 0) {
            int nonSeriousAlerts = totalAlerts - seriousAlerts;
            complianceRate = BigDecimal.valueOf(nonSeriousAlerts)
                    .divide(BigDecimal.valueOf(totalAlerts), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        report.setComplianceRate(complianceRate);

        report.setAccidentCount(0);
        report.setGenerateTime(LocalDateTime.now());

        return report;
    }

    private void generateRegionStats(LocalDate reportDate, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        LambdaQueryWrapper<Enterprise> entWrapper = new LambdaQueryWrapper<>();
        entWrapper.select(Enterprise::getRegionCode, Enterprise::getRegionName)
                .groupBy(Enterprise::getRegionCode, Enterprise::getRegionName);
        List<Enterprise> enterprises = enterpriseMapper.selectList(entWrapper);

        Map<String, String> regionNameMap = enterprises.stream()
                .filter(e -> e.getRegionCode() != null)
                .collect(Collectors.toMap(Enterprise::getRegionCode, Enterprise::getRegionName, (a, b) -> a));

        for (Map.Entry<String, String> entry : regionNameMap.entrySet()) {
            String regionCode = entry.getKey();
            String regionName = entry.getValue();

            RegionStat regionStat = new RegionStat();
            regionStat.setStatDate(reportDate);
            regionStat.setRegionCode(regionCode);
            regionStat.setRegionName(regionName);

            LambdaQueryWrapper<Enterprise> regionEntWrapper = new LambdaQueryWrapper<>();
            regionEntWrapper.eq(Enterprise::getRegionCode, regionCode)
                    .le(Enterprise::getCreateTime, endOfDay);
            regionStat.setEnterpriseCount(Math.toIntExact(enterpriseMapper.selectCount(regionEntWrapper)));

            LambdaQueryWrapper<Permit> regionPermitWrapper = new LambdaQueryWrapper<>();
            regionPermitWrapper.inSql(Permit::getEnterpriseId,
                    "SELECT id FROM ent_enterprise WHERE region_code = '" + regionCode + "'")
                    .eq(Permit::getStatus, PERMIT_STATUS_VALID);
            regionStat.setPermitCount(Math.toIntExact(permitMapper.selectCount(regionPermitWrapper)));

            LambdaQueryWrapper<Waybill> regionWaybillWrapper = new LambdaQueryWrapper<>();
            regionWaybillWrapper.inSql(Waybill::getEnterpriseId,
                    "SELECT id FROM ent_enterprise WHERE region_code = '" + regionCode + "'")
                    .ge(Waybill::getCreateTime, startOfDay)
                    .le(Waybill::getCreateTime, endOfDay);
            regionStat.setWaybillCount(Math.toIntExact(waybillMapper.selectCount(regionWaybillWrapper)));

            List<Waybill> regionWaybillList = waybillMapper.selectList(regionWaybillWrapper);
            BigDecimal transportQuantity = BigDecimal.ZERO;
            for (Waybill waybill : regionWaybillList) {
                if (waybill.getChemicalQuantity() != null) {
                    transportQuantity = transportQuantity.add(waybill.getChemicalQuantity());
                }
            }
            regionStat.setTransportQuantity(transportQuantity);

            LambdaQueryWrapper<Alert> regionAlertWrapper = new LambdaQueryWrapper<>();
            regionAlertWrapper.inSql(Alert::getEnterpriseId,
                    "SELECT id FROM ent_enterprise WHERE region_code = '" + regionCode + "'")
                    .ge(Alert::getCreateTime, startOfDay)
                    .le(Alert::getCreateTime, endOfDay);
            regionStat.setAlertCount(Math.toIntExact(alertMapper.selectCount(regionAlertWrapper)));

            LambdaQueryWrapper<Alert> regionSeriousAlertWrapper = new LambdaQueryWrapper<>();
            regionSeriousAlertWrapper.inSql(Alert::getEnterpriseId,
                            "SELECT id FROM ent_enterprise WHERE region_code = '" + regionCode + "'")
                    .ge(Alert::getCreateTime, startOfDay)
                    .le(Alert::getCreateTime, endOfDay)
                    .and(w -> w.eq(Alert::getAlertLevel, ALERT_LEVEL_SERIOUS).or().eq(Alert::getAlertLevel, ALERT_LEVEL_CRITICAL));
            regionStat.setSeriousAlertCount(Math.toIntExact(alertMapper.selectCount(regionSeriousAlertWrapper)));

            regionStat.setDisposalCount(0);
            regionStat.setDisposalQuantity(BigDecimal.ZERO);

            BigDecimal complianceRate = BigDecimal.valueOf(100);
            if (regionStat.getAlertCount() > 0) {
                int nonSerious = regionStat.getAlertCount() - regionStat.getSeriousAlertCount();
                complianceRate = BigDecimal.valueOf(nonSerious)
                        .divide(BigDecimal.valueOf(regionStat.getAlertCount()), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
            }
            regionStat.setComplianceRate(complianceRate);

            regionStat.setAccidentCount(0);

            LambdaQueryWrapper<RegionStat> existWrapper = new LambdaQueryWrapper<>();
            existWrapper.eq(RegionStat::getStatDate, reportDate)
                    .eq(RegionStat::getRegionCode, regionCode);
            RegionStat exist = regionStatMapper.selectOne(existWrapper);
            if (exist == null) {
                regionStatMapper.insert(regionStat);
            } else {
                regionStat.setId(exist.getId());
                regionStatMapper.updateById(regionStat);
            }
        }
    }

    private void generatePhaseStats(LocalDate reportDate, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        Map<Integer, String> phaseMap = new HashMap<>();
        phaseMap.put(ENTERPRISE_TYPE_PRODUCER, "生产");
        phaseMap.put(ENTERPRISE_TYPE_STORAGE, "储存");
        phaseMap.put(ENTERPRISE_TYPE_TRANSPORTER, "运输");
        phaseMap.put(ENTERPRISE_TYPE_CONSUMER, "使用");
        phaseMap.put(ENTERPRISE_TYPE_DISPOSAL, "废弃处置");

        for (Map.Entry<Integer, String> entry : phaseMap.entrySet()) {
            Integer phase = entry.getKey();
            String phaseName = entry.getValue();

            PhaseStat phaseStat = new PhaseStat();
            phaseStat.setStatDate(reportDate);
            phaseStat.setPhase(phase);
            phaseStat.setPhaseName(phaseName);

            LambdaQueryWrapper<Enterprise> phaseEntWrapper = new LambdaQueryWrapper<>();
            phaseEntWrapper.eq(Enterprise::getType, phase)
                    .le(Enterprise::getCreateTime, endOfDay);
            Integer totalCount = Math.toIntExact(enterpriseMapper.selectCount(phaseEntWrapper));
            phaseStat.setTotalCount(totalCount);

            phaseStat.setCompliantCount(totalCount);
            phaseStat.setComplianceRate(BigDecimal.valueOf(100));

            LambdaQueryWrapper<Alert> phaseAlertWrapper = new LambdaQueryWrapper<>();
            phaseAlertWrapper.inSql(Alert::getEnterpriseId,
                            "SELECT id FROM ent_enterprise WHERE type = " + phase)
                    .ge(Alert::getCreateTime, startOfDay)
                    .le(Alert::getCreateTime, endOfDay);
            Integer incidentCount = Math.toIntExact(alertMapper.selectCount(phaseAlertWrapper));
            phaseStat.setIncidentCount(incidentCount);

            phaseStat.setAvgResponseTime(BigDecimal.ZERO);

            LambdaQueryWrapper<PhaseStat> existWrapper = new LambdaQueryWrapper<>();
            existWrapper.eq(PhaseStat::getStatDate, reportDate)
                    .eq(PhaseStat::getPhase, phase);
            PhaseStat exist = phaseStatMapper.selectOne(existWrapper);
            if (exist == null) {
                phaseStatMapper.insert(phaseStat);
            } else {
                phaseStat.setId(exist.getId());
                phaseStatMapper.updateById(phaseStat);
            }
        }
    }

    private void sendReportNotification(LocalDate reportDate, DailyReport dailyReport) {
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getStatus, 1);
        List<SysUser> users = sysUserMapper.selectList(userWrapper);

        List<Long> adminIds = users.stream()
                .map(SysUser::getId)
                .collect(Collectors.toList());

        if (adminIds.isEmpty()) {
            log.warn("没有找到管理员用户，跳过日报通知");
            return;
        }

        String title = reportDate + " 每日监管报表";
        String content = String.format(
                "%s 危险化学品监管日报已生成。\n企业总数：%d家\n许可总数：%d个\n当日新增许可：%d个\n运单总数：%d单\n当日新增运单：%d单\n当日告警总数：%d起\n当日处理告警：%d起\n严重告警：%d起\n合规率：%.2f%%",
                reportDate,
                dailyReport.getTotalEnterprises(),
                dailyReport.getTotalPermits(),
                dailyReport.getNewPermits(),
                dailyReport.getTotalWaybills(),
                dailyReport.getNewWaybills(),
                dailyReport.getTotalAlerts(),
                dailyReport.getHandledAlerts(),
                dailyReport.getSeriousAlerts(),
                dailyReport.getComplianceRate()
        );

        try {
            messageService.pushByBusinessType("report", dailyReport.getId(), title, content, adminIds);
            log.info("日报通知已发送，接收人数：{}", adminIds.size());
        } catch (Exception e) {
            log.error("发送日报通知失败", e);
        }
    }
}
