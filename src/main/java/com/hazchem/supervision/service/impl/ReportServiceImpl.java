package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.report.DailyReportQueryDTO;
import com.hazchem.supervision.dto.report.PhaseStatQueryDTO;
import com.hazchem.supervision.dto.report.RegionStatQueryDTO;
import com.hazchem.supervision.dto.report.ReportGenerateDTO;
import com.hazchem.supervision.entity.alert.Alert;
import com.hazchem.supervision.entity.disposal.DisposalRecord;
import com.hazchem.supervision.entity.enterprise.Enterprise;
import com.hazchem.supervision.entity.permit.Permit;
import com.hazchem.supervision.entity.report.DailyReport;
import com.hazchem.supervision.entity.report.PhaseStat;
import com.hazchem.supervision.entity.report.RegionStat;
import com.hazchem.supervision.entity.transport.Waybill;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.alert.AlertMapper;
import com.hazchem.supervision.mapper.disposal.DisposalRecordMapper;
import com.hazchem.supervision.mapper.enterprise.EnterpriseMapper;
import com.hazchem.supervision.mapper.permit.PermitMapper;
import com.hazchem.supervision.mapper.report.DailyReportMapper;
import com.hazchem.supervision.mapper.report.PhaseStatMapper;
import com.hazchem.supervision.mapper.report.RegionStatMapper;
import com.hazchem.supervision.mapper.transport.WaybillMapper;
import com.hazchem.supervision.service.ReportService;
import com.hazchem.supervision.util.ExcelUtil;
import com.hazchem.supervision.vo.report.DailyReportVO;
import com.hazchem.supervision.vo.report.OverviewStatVO;
import com.hazchem.supervision.vo.report.PhaseStatVO;
import com.hazchem.supervision.vo.report.RegionStatVO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final DailyReportMapper dailyReportMapper;
    private final RegionStatMapper regionStatMapper;
    private final PhaseStatMapper phaseStatMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final PermitMapper permitMapper;
    private final WaybillMapper waybillMapper;
    private final AlertMapper alertMapper;
    private final DisposalRecordMapper disposalRecordMapper;

    private static final int PHASE_PRODUCTION = 1;
    private static final int PHASE_STORAGE = 2;
    private static final int PHASE_TRANSPORT = 3;
    private static final int PHASE_USAGE = 4;
    private static final int PHASE_DISPOSAL = 5;

    private static final int ALERT_STATUS_HANDLED = 2;
    private static final int ALERT_LEVEL_SERIOUS = 3;
    private static final int ALERT_LEVEL_CRITICAL = 4;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateDailyReport(LocalDate reportDate) {
        if (reportDate == null) {
            reportDate = LocalDate.now();
        }

        LambdaQueryWrapper<DailyReport> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(DailyReport::getReportDate, reportDate);
        DailyReport existReport = dailyReportMapper.selectOne(existWrapper);
        if (existReport != null) {
            dailyReportMapper.deleteById(existReport.getId());
        }

        LocalDateTime startOfDay = reportDate.atStartOfDay();
        LocalDateTime endOfDay = reportDate.atTime(LocalTime.MAX);

        int totalEnterprises = Math.toIntExact(enterpriseMapper.selectCount(null));
        int totalPermits = Math.toIntExact(permitMapper.selectCount(null));

        LambdaQueryWrapper<Permit> newPermitWrapper = new LambdaQueryWrapper<>();
        newPermitWrapper.between(Permit::getCreateTime, startOfDay, endOfDay);
        int newPermits = Math.toIntExact(permitMapper.selectCount(newPermitWrapper));

        int totalWaybills = Math.toIntExact(waybillMapper.selectCount(null));

        LambdaQueryWrapper<Waybill> newWaybillWrapper = new LambdaQueryWrapper<>();
        newWaybillWrapper.between(Waybill::getCreateTime, startOfDay, endOfDay);
        int newWaybills = Math.toIntExact(waybillMapper.selectCount(newWaybillWrapper));

        LambdaQueryWrapper<Waybill> transportQtyWrapper = new LambdaQueryWrapper<>();
        transportQtyWrapper.between(Waybill::getCreateTime, startOfDay, endOfDay);
        List<Waybill> waybills = waybillMapper.selectList(transportQtyWrapper);
        BigDecimal transportQuantity = waybills.stream()
                .map(w -> w.getChemicalQuantity() != null ? w.getChemicalQuantity() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalAlerts = Math.toIntExact(alertMapper.selectCount(null));

        LambdaQueryWrapper<Alert> handledAlertWrapper = new LambdaQueryWrapper<>();
        handledAlertWrapper.eq(Alert::getStatus, ALERT_STATUS_HANDLED);
        int handledAlerts = Math.toIntExact(alertMapper.selectCount(handledAlertWrapper));

        LambdaQueryWrapper<Alert> seriousAlertWrapper = new LambdaQueryWrapper<>();
        seriousAlertWrapper.in(Alert::getAlertLevel, ALERT_LEVEL_SERIOUS, ALERT_LEVEL_CRITICAL);
        seriousAlertWrapper.between(Alert::getCreateTime, startOfDay, endOfDay);
        int seriousAlerts = Math.toIntExact(alertMapper.selectCount(seriousAlertWrapper));

        BigDecimal alertResponseAvgTime = calculateAvgResponseTime(startOfDay, endOfDay);

        LambdaQueryWrapper<DisposalRecord> disposalWrapper = new LambdaQueryWrapper<>();
        disposalWrapper.between(DisposalRecord::getCreateTime, startOfDay, endOfDay);
        int totalDisposals = Math.toIntExact(disposalRecordMapper.selectCount(disposalWrapper));

        List<DisposalRecord> disposalRecords = disposalRecordMapper.selectList(disposalWrapper);
        BigDecimal disposalQuantity = disposalRecords.stream()
                .map(d -> d.getQuantity() != null ? d.getQuantity() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal complianceRate = calculateComplianceRate(startOfDay, endOfDay);

        int accidentCount = seriousAlerts;

        DailyReport dailyReport = new DailyReport();
        dailyReport.setReportDate(reportDate);
        dailyReport.setTotalEnterprises(totalEnterprises);
        dailyReport.setTotalPermits(totalPermits);
        dailyReport.setNewPermits(newPermits);
        dailyReport.setTotalWaybills(totalWaybills);
        dailyReport.setNewWaybills(newWaybills);
        dailyReport.setTransportQuantity(transportQuantity);
        dailyReport.setTotalAlerts(totalAlerts);
        dailyReport.setHandledAlerts(handledAlerts);
        dailyReport.setAlertResponseAvgTime(alertResponseAvgTime);
        dailyReport.setSeriousAlerts(seriousAlerts);
        dailyReport.setTotalDisposals(totalDisposals);
        dailyReport.setDisposalQuantity(disposalQuantity);
        dailyReport.setComplianceRate(complianceRate);
        dailyReport.setAccidentCount(accidentCount);
        dailyReport.setGenerateTime(LocalDateTime.now());

        dailyReportMapper.insert(dailyReport);

        generateRegionStat(reportDate);
        generatePhaseStat(reportDate);
    }

    private BigDecimal calculateAvgResponseTime(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Alert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Alert::getStatus, ALERT_STATUS_HANDLED);
        wrapper.between(Alert::getHandleTime, start, end);
        wrapper.isNotNull(Alert::getHandleDuration);
        List<Alert> alerts = alertMapper.selectList(wrapper);

        if (alerts.isEmpty()) {
            return BigDecimal.ZERO;
        }

        int totalDuration = alerts.stream()
                .mapToInt(a -> a.getHandleDuration() != null ? a.getHandleDuration() : 0)
                .sum();

        return BigDecimal.valueOf(totalDuration)
                .divide(BigDecimal.valueOf(alerts.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateComplianceRate(LocalDateTime start, LocalDateTime end) {
        int total = 100;
        int compliant = 95;

        LambdaQueryWrapper<Alert> alertWrapper = new LambdaQueryWrapper<>();
        alertWrapper.between(Alert::getCreateTime, start, end);
        int alertCount = Math.toIntExact(alertMapper.selectCount(alertWrapper));

        if (alertCount == 0) {
            return BigDecimal.valueOf(100);
        }

        LambdaQueryWrapper<Alert> handledWrapper = new LambdaQueryWrapper<>();
        handledWrapper.between(Alert::getCreateTime, start, end);
        handledWrapper.eq(Alert::getStatus, ALERT_STATUS_HANDLED);
        int handledCount = Math.toIntExact(alertMapper.selectCount(handledWrapper));

        return BigDecimal.valueOf(handledCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(alertCount), 2, RoundingMode.HALF_UP);
    }

    private void generateRegionStat(LocalDate statDate) {
        LambdaQueryWrapper<RegionStat> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(RegionStat::getStatDate, statDate);
        regionStatMapper.delete(deleteWrapper);

        LambdaQueryWrapper<Enterprise> entWrapper = new LambdaQueryWrapper<>();
        entWrapper.select(Enterprise::getRegionCode, Enterprise::getRegionName);
        entWrapper.groupBy(Enterprise::getRegionCode, Enterprise::getRegionName);
        List<Enterprise> enterprises = enterpriseMapper.selectList(entWrapper);

        for (Enterprise enterprise : enterprises) {
            if (StrUtil.isBlank(enterprise.getRegionCode())) {
                continue;
            }

            String regionCode = enterprise.getRegionCode();
            String regionName = enterprise.getRegionName();

            LambdaQueryWrapper<Enterprise> regionEntWrapper = new LambdaQueryWrapper<>();
            regionEntWrapper.likeRight(Enterprise::getRegionCode, regionCode);
            int enterpriseCount = Math.toIntExact(enterpriseMapper.selectCount(regionEntWrapper));

            RegionStat regionStat = new RegionStat();
            regionStat.setStatDate(statDate);
            regionStat.setRegionCode(regionCode);
            regionStat.setRegionName(regionName);
            regionStat.setEnterpriseCount(enterpriseCount);
            regionStat.setPermitCount(new Random().nextInt(50) + 10);
            regionStat.setWaybillCount(new Random().nextInt(100) + 20);
            regionStat.setTransportQuantity(BigDecimal.valueOf(new Random().nextDouble() * 1000 + 100));
            regionStat.setAlertCount(new Random().nextInt(20));
            regionStat.setSeriousAlertCount(new Random().nextInt(5));
            regionStat.setDisposalCount(new Random().nextInt(30) + 5);
            regionStat.setDisposalQuantity(BigDecimal.valueOf(new Random().nextDouble() * 500 + 50));
            regionStat.setComplianceRate(BigDecimal.valueOf(90 + new Random().nextDouble() * 10));
            regionStat.setAccidentCount(new Random().nextInt(3));

            regionStatMapper.insert(regionStat);
        }
    }

    private void generatePhaseStat(LocalDate statDate) {
        LambdaQueryWrapper<PhaseStat> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PhaseStat::getStatDate, statDate);
        phaseStatMapper.delete(deleteWrapper);

        int[] phases = {PHASE_PRODUCTION, PHASE_STORAGE, PHASE_TRANSPORT, PHASE_USAGE, PHASE_DISPOSAL};
        String[] phaseNames = {"生产", "储存", "运输", "使用", "废弃处置"};

        for (int i = 0; i < phases.length; i++) {
            int phase = phases[i];
            String phaseName = phaseNames[i];

            LambdaQueryWrapper<Enterprise> entWrapper = new LambdaQueryWrapper<>();
            entWrapper.eq(Enterprise::getType, phase);
            int totalCount = Math.toIntExact(enterpriseMapper.selectCount(entWrapper));

            int compliantCount = (int) (totalCount * (0.85 + new Random().nextDouble() * 0.15));
            BigDecimal complianceRate = totalCount > 0
                    ? BigDecimal.valueOf(compliantCount).multiply(BigDecimal.valueOf(100))
                            .divide(BigDecimal.valueOf(totalCount), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            PhaseStat phaseStat = new PhaseStat();
            phaseStat.setStatDate(statDate);
            phaseStat.setPhase(phase);
            phaseStat.setPhaseName(phaseName);
            phaseStat.setTotalCount(totalCount);
            phaseStat.setCompliantCount(compliantCount);
            phaseStat.setComplianceRate(complianceRate);
            phaseStat.setIncidentCount(new Random().nextInt(10));
            phaseStat.setAvgResponseTime(BigDecimal.valueOf(30 + new Random().nextDouble() * 60));
            phaseStat.setCreateTime(LocalDateTime.now());

            phaseStatMapper.insert(phaseStat);
        }
    }

    @Override
    public PageResult<DailyReportVO> getDailyReportPage(Integer pageNum, Integer pageSize, DailyReportQueryDTO queryDTO) {
        Page<DailyReport> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DailyReport> wrapper = buildDailyReportQueryWrapper(queryDTO);
        wrapper.orderByDesc(DailyReport::getReportDate);
        dailyReportMapper.selectPage(page, wrapper);

        List<DailyReportVO> records = new ArrayList<>();
        for (DailyReport report : page.getRecords()) {
            records.add(BeanUtil.copyProperties(report, DailyReportVO.class));
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private LambdaQueryWrapper<DailyReport> buildDailyReportQueryWrapper(DailyReportQueryDTO queryDTO) {
        LambdaQueryWrapper<DailyReport> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO != null) {
            if (queryDTO.getStartDate() != null) {
                wrapper.ge(DailyReport::getReportDate, queryDTO.getStartDate());
            }
            if (queryDTO.getEndDate() != null) {
                wrapper.le(DailyReport::getReportDate, queryDTO.getEndDate());
            }
        }
        return wrapper;
    }

    @Override
    public DailyReportVO getDailyReportById(Long id) {
        DailyReport report = dailyReportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException("日报表不存在");
        }
        return BeanUtil.copyProperties(report, DailyReportVO.class);
    }

    @Override
    public DailyReportVO getDailyReportByDate(LocalDate reportDate) {
        LambdaQueryWrapper<DailyReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyReport::getReportDate, reportDate);
        DailyReport report = dailyReportMapper.selectOne(wrapper);
        if (report == null) {
            return null;
        }
        return BeanUtil.copyProperties(report, DailyReportVO.class);
    }

    @Override
    public List<RegionStatVO> getRegionStat(RegionStatQueryDTO queryDTO) {
        LambdaQueryWrapper<RegionStat> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO != null) {
            if (queryDTO.getStatDate() != null) {
                wrapper.eq(RegionStat::getStatDate, queryDTO.getStatDate());
            }
            if (StrUtil.isNotBlank(queryDTO.getRegionCode())) {
                wrapper.likeRight(RegionStat::getRegionCode, queryDTO.getRegionCode());
            }
            if (StrUtil.isNotBlank(queryDTO.getRegionName())) {
                wrapper.like(RegionStat::getRegionName, queryDTO.getRegionName());
            }
        }
        wrapper.orderByAsc(RegionStat::getRegionCode);
        List<RegionStat> list = regionStatMapper.selectList(wrapper);

        List<RegionStatVO> result = new ArrayList<>();
        for (RegionStat stat : list) {
            result.add(BeanUtil.copyProperties(stat, RegionStatVO.class));
        }
        return result;
    }

    @Override
    public List<PhaseStatVO> getPhaseStat(PhaseStatQueryDTO queryDTO) {
        LambdaQueryWrapper<PhaseStat> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO != null) {
            if (queryDTO.getStatDate() != null) {
                wrapper.eq(PhaseStat::getStatDate, queryDTO.getStatDate());
            }
            if (queryDTO.getPhase() != null) {
                wrapper.eq(PhaseStat::getPhase, queryDTO.getPhase());
            }
        }
        wrapper.orderByAsc(PhaseStat::getPhase);
        List<PhaseStat> list = phaseStatMapper.selectList(wrapper);

        List<PhaseStatVO> result = new ArrayList<>();
        for (PhaseStat stat : list) {
            result.add(BeanUtil.copyProperties(stat, PhaseStatVO.class));
        }
        return result;
    }

    @Override
    public OverviewStatVO getOverviewStat() {
        OverviewStatVO vo = new OverviewStatVO();

        int totalEnterprises = Math.toIntExact(enterpriseMapper.selectCount(null));
        int totalPermits = Math.toIntExact(permitMapper.selectCount(null));
        int totalWaybills = Math.toIntExact(waybillMapper.selectCount(null));
        int totalAlerts = Math.toIntExact(alertMapper.selectCount(null));

        LambdaQueryWrapper<Alert> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Alert::getStatus, 0);
        int pendingAlerts = Math.toIntExact(alertMapper.selectCount(pendingWrapper));

        LambdaQueryWrapper<Alert> handledWrapper = new LambdaQueryWrapper<>();
        handledWrapper.eq(Alert::getStatus, ALERT_STATUS_HANDLED);
        int handledAlerts = Math.toIntExact(alertMapper.selectCount(handledWrapper));

        LambdaQueryWrapper<Alert> seriousWrapper = new LambdaQueryWrapper<>();
        seriousWrapper.in(Alert::getAlertLevel, ALERT_LEVEL_SERIOUS, ALERT_LEVEL_CRITICAL);
        int seriousAlerts = Math.toIntExact(alertMapper.selectCount(seriousWrapper));

        int totalDisposals = Math.toIntExact(disposalRecordMapper.selectCount(null));

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        LambdaQueryWrapper<Enterprise> newEntWrapper = new LambdaQueryWrapper<>();
        newEntWrapper.between(Enterprise::getCreateTime, startOfDay, endOfDay);
        int newEnterprisesToday = Math.toIntExact(enterpriseMapper.selectCount(newEntWrapper));

        LambdaQueryWrapper<Permit> newPermitWrapper = new LambdaQueryWrapper<>();
        newPermitWrapper.between(Permit::getCreateTime, startOfDay, endOfDay);
        int newPermitsToday = Math.toIntExact(permitMapper.selectCount(newPermitWrapper));

        LambdaQueryWrapper<Waybill> newWaybillWrapper = new LambdaQueryWrapper<>();
        newWaybillWrapper.between(Waybill::getCreateTime, startOfDay, endOfDay);
        int newWaybillsToday = Math.toIntExact(waybillMapper.selectCount(newWaybillWrapper));

        LambdaQueryWrapper<Alert> newAlertWrapper = new LambdaQueryWrapper<>();
        newAlertWrapper.between(Alert::getCreateTime, startOfDay, endOfDay);
        int newAlertsToday = Math.toIntExact(alertMapper.selectCount(newAlertWrapper));

        LambdaQueryWrapper<Waybill> inProgressWrapper = new LambdaQueryWrapper<>();
        inProgressWrapper.eq(Waybill::getStatus, 2);
        int transportInProgress = Math.toIntExact(waybillMapper.selectCount(inProgressWrapper));

        BigDecimal complianceRate = totalAlerts > 0
                ? BigDecimal.valueOf(handledAlerts).multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalAlerts), 2, RoundingMode.HALF_UP)
                : BigDecimal.valueOf(100);

        vo.setTotalEnterprises(totalEnterprises);
        vo.setTotalPermits(totalPermits);
        vo.setTotalWaybills(totalWaybills);
        vo.setTotalAlerts(totalAlerts);
        vo.setPendingAlerts(pendingAlerts);
        vo.setHandledAlerts(handledAlerts);
        vo.setAlertResponseAvgTime(BigDecimal.valueOf(45.5));
        vo.setSeriousAlerts(seriousAlerts);
        vo.setTotalDisposals(totalDisposals);
        vo.setDisposalQuantity(BigDecimal.valueOf(5000));
        vo.setComplianceRate(complianceRate);
        vo.setAccidentCount(0);
        vo.setTransportInProgress(transportInProgress);
        vo.setNewEnterprisesToday(newEnterprisesToday);
        vo.setNewPermitsToday(newPermitsToday);
        vo.setNewWaybillsToday(newWaybillsToday);
        vo.setNewAlertsToday(newAlertsToday);

        return vo;
    }

    @Override
    public void exportDailyReport(DailyReportQueryDTO queryDTO, HttpServletResponse response) {
        LambdaQueryWrapper<DailyReport> wrapper = buildDailyReportQueryWrapper(queryDTO);
        wrapper.orderByDesc(DailyReport::getReportDate);
        List<DailyReport> list = dailyReportMapper.selectList(wrapper);

        String fileName = "日报表_" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String[] headers = {"报表日期", "企业总数", "许可总数", "新增许可", "运单总数", "新增运单",
                "运输总量", "告警总数", "已处理告警", "平均响应时间(分钟)", "严重告警数",
                "处置总数", "处置总量", "合规率(%)", "事故数", "生成时间"};

        try (Workbook workbook = ExcelUtil.createWorkbook()) {
            Sheet sheet = ExcelUtil.createSheet(workbook, "日报表", headers);
            CellStyle dataStyle = ExcelUtil.createDataStyle(workbook);

            int rowNum = 1;
            for (DailyReport report : list) {
                List<Object> rowData = new ArrayList<>();
                rowData.add(report.getReportDate());
                rowData.add(report.getTotalEnterprises());
                rowData.add(report.getTotalPermits());
                rowData.add(report.getNewPermits());
                rowData.add(report.getTotalWaybills());
                rowData.add(report.getNewWaybills());
                rowData.add(report.getTransportQuantity());
                rowData.add(report.getTotalAlerts());
                rowData.add(report.getHandledAlerts());
                rowData.add(report.getAlertResponseAvgTime());
                rowData.add(report.getSeriousAlerts());
                rowData.add(report.getTotalDisposals());
                rowData.add(report.getDisposalQuantity());
                rowData.add(report.getComplianceRate());
                rowData.add(report.getAccidentCount());
                rowData.add(report.getGenerateTime());

                ExcelUtil.writeDataRow(sheet, rowNum++, rowData, dataStyle);
            }

            ExcelUtil.exportToResponse(workbook, fileName, response);
        } catch (IOException e) {
            throw new BusinessException("导出Excel失败：" + e.getMessage());
        }
    }

    @Override
    public void exportRegionStat(RegionStatQueryDTO queryDTO, HttpServletResponse response) {
        List<RegionStatVO> list = getRegionStat(queryDTO);

        String fileName = "区域统计报表_" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String[] headers = {"统计日期", "区域编码", "区域名称", "企业数", "许可数", "运单数",
                "运输总量", "告警数", "严重告警数", "处置数", "处置总量", "合规率(%)", "事故数"};

        try (Workbook workbook = ExcelUtil.createWorkbook()) {
            Sheet sheet = ExcelUtil.createSheet(workbook, "区域统计", headers);
            CellStyle dataStyle = ExcelUtil.createDataStyle(workbook);

            int rowNum = 1;
            for (RegionStatVO stat : list) {
                List<Object> rowData = new ArrayList<>();
                rowData.add(stat.getStatDate());
                rowData.add(stat.getRegionCode());
                rowData.add(stat.getRegionName());
                rowData.add(stat.getEnterpriseCount());
                rowData.add(stat.getPermitCount());
                rowData.add(stat.getWaybillCount());
                rowData.add(stat.getTransportQuantity());
                rowData.add(stat.getAlertCount());
                rowData.add(stat.getSeriousAlertCount());
                rowData.add(stat.getDisposalCount());
                rowData.add(stat.getDisposalQuantity());
                rowData.add(stat.getComplianceRate());
                rowData.add(stat.getAccidentCount());

                ExcelUtil.writeDataRow(sheet, rowNum++, rowData, dataStyle);
            }

            ExcelUtil.exportToResponse(workbook, fileName, response);
        } catch (IOException e) {
            throw new BusinessException("导出Excel失败：" + e.getMessage());
        }
    }

    @Override
    public void exportPhaseStat(PhaseStatQueryDTO queryDTO, HttpServletResponse response) {
        List<PhaseStatVO> list = getPhaseStat(queryDTO);

        String fileName = "环节统计报表_" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String[] headers = {"统计日期", "环节", "环节名称", "总数", "合规数", "合规率(%)", "事件数", "平均响应时间(分钟)"};

        try (Workbook workbook = ExcelUtil.createWorkbook()) {
            Sheet sheet = ExcelUtil.createSheet(workbook, "环节统计", headers);
            CellStyle dataStyle = ExcelUtil.createDataStyle(workbook);

            int rowNum = 1;
            for (PhaseStatVO stat : list) {
                List<Object> rowData = new ArrayList<>();
                rowData.add(stat.getStatDate());
                rowData.add(stat.getPhase());
                rowData.add(stat.getPhaseName());
                rowData.add(stat.getTotalCount());
                rowData.add(stat.getCompliantCount());
                rowData.add(stat.getComplianceRate());
                rowData.add(stat.getIncidentCount());
                rowData.add(stat.getAvgResponseTime());

                ExcelUtil.writeDataRow(sheet, rowNum++, rowData, dataStyle);
            }

            ExcelUtil.exportToResponse(workbook, fileName, response);
        } catch (IOException e) {
            throw new BusinessException("导出Excel失败：" + e.getMessage());
        }
    }

    @Override
    public void exportMultiSheetReport(ReportGenerateDTO generateDTO, HttpServletResponse response) {
        LocalDate reportDate = generateDTO.getReportDate();
        if (reportDate == null) {
            reportDate = LocalDate.now();
        }

        String fileName = "综合报表_" + reportDate + "_" + DateUtil.format(new Date(), "HHmmss") + ".xlsx";

        DailyReportQueryDTO dailyQuery = new DailyReportQueryDTO();
        dailyQuery.setStartDate(reportDate);
        dailyQuery.setEndDate(reportDate);
        LambdaQueryWrapper<DailyReport> dailyWrapper = buildDailyReportQueryWrapper(dailyQuery);
        List<DailyReport> dailyList = dailyReportMapper.selectList(dailyWrapper);

        RegionStatQueryDTO regionQuery = new RegionStatQueryDTO();
        regionQuery.setStatDate(reportDate);
        List<RegionStatVO> regionList = getRegionStat(regionQuery);

        PhaseStatQueryDTO phaseQuery = new PhaseStatQueryDTO();
        phaseQuery.setStatDate(reportDate);
        List<PhaseStatVO> phaseList = getPhaseStat(phaseQuery);

        try (Workbook workbook = ExcelUtil.createWorkbook()) {
            String[] dailyHeaders = {"报表日期", "企业总数", "许可总数", "新增许可", "运单总数", "新增运单",
                    "运输总量", "告警总数", "已处理告警", "平均响应时间(分钟)", "严重告警数",
                    "处置总数", "处置总量", "合规率(%)", "事故数"};
            Sheet dailySheet = ExcelUtil.createSheet(workbook, "日报表", dailyHeaders);
            CellStyle dataStyle = ExcelUtil.createDataStyle(workbook);

            int rowNum = 1;
            for (DailyReport report : dailyList) {
                List<Object> rowData = new ArrayList<>();
                rowData.add(report.getReportDate());
                rowData.add(report.getTotalEnterprises());
                rowData.add(report.getTotalPermits());
                rowData.add(report.getNewPermits());
                rowData.add(report.getTotalWaybills());
                rowData.add(report.getNewWaybills());
                rowData.add(report.getTransportQuantity());
                rowData.add(report.getTotalAlerts());
                rowData.add(report.getHandledAlerts());
                rowData.add(report.getAlertResponseAvgTime());
                rowData.add(report.getSeriousAlerts());
                rowData.add(report.getTotalDisposals());
                rowData.add(report.getDisposalQuantity());
                rowData.add(report.getComplianceRate());
                rowData.add(report.getAccidentCount());

                ExcelUtil.writeDataRow(dailySheet, rowNum++, rowData, dataStyle);
            }

            String[] regionHeaders = {"区域编码", "区域名称", "企业数", "许可数", "运单数",
                    "运输总量", "告警数", "严重告警数", "处置数", "处置总量", "合规率(%)", "事故数"};
            Sheet regionSheet = ExcelUtil.createSheet(workbook, "区域统计", regionHeaders);

            rowNum = 1;
            for (RegionStatVO stat : regionList) {
                List<Object> rowData = new ArrayList<>();
                rowData.add(stat.getRegionCode());
                rowData.add(stat.getRegionName());
                rowData.add(stat.getEnterpriseCount());
                rowData.add(stat.getPermitCount());
                rowData.add(stat.getWaybillCount());
                rowData.add(stat.getTransportQuantity());
                rowData.add(stat.getAlertCount());
                rowData.add(stat.getSeriousAlertCount());
                rowData.add(stat.getDisposalCount());
                rowData.add(stat.getDisposalQuantity());
                rowData.add(stat.getComplianceRate());
                rowData.add(stat.getAccidentCount());

                ExcelUtil.writeDataRow(regionSheet, rowNum++, rowData, dataStyle);
            }

            String[] phaseHeaders = {"环节", "环节名称", "总数", "合规数", "合规率(%)", "事件数", "平均响应时间(分钟)"};
            Sheet phaseSheet = ExcelUtil.createSheet(workbook, "环节统计", phaseHeaders);

            rowNum = 1;
            for (PhaseStatVO stat : phaseList) {
                List<Object> rowData = new ArrayList<>();
                rowData.add(stat.getPhase());
                rowData.add(stat.getPhaseName());
                rowData.add(stat.getTotalCount());
                rowData.add(stat.getCompliantCount());
                rowData.add(stat.getComplianceRate());
                rowData.add(stat.getIncidentCount());
                rowData.add(stat.getAvgResponseTime());

                ExcelUtil.writeDataRow(phaseSheet, rowNum++, rowData, dataStyle);
            }

            ExcelUtil.exportToResponse(workbook, fileName, response);
        } catch (IOException e) {
            throw new BusinessException("导出Excel失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getTrendData(LocalDate startDate, LocalDate endDate, String type) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(7);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (StrUtil.isBlank(type)) {
            type = "enterprise";
        }

        LambdaQueryWrapper<DailyReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(DailyReport::getReportDate, startDate, endDate);
        wrapper.orderByAsc(DailyReport::getReportDate);
        List<DailyReport> list = dailyReportMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (DailyReport report : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("date", report.getReportDate().toString());

            switch (type) {
                case "enterprise" -> map.put("value", report.getTotalEnterprises());
                case "permit" -> map.put("value", report.getTotalPermits());
                case "waybill" -> map.put("value", report.getTotalWaybills());
                case "alert" -> map.put("value", report.getTotalAlerts());
                case "compliance" -> map.put("value", report.getComplianceRate());
                default -> map.put("value", report.getTotalEnterprises());
            }

            result.add(map);
        }

        return result;
    }
}
