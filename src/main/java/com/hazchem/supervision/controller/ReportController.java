package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.report.DailyReportQueryDTO;
import com.hazchem.supervision.dto.report.PhaseStatQueryDTO;
import com.hazchem.supervision.dto.report.RegionStatQueryDTO;
import com.hazchem.supervision.dto.report.ReportGenerateDTO;
import com.hazchem.supervision.service.ReportService;
import com.hazchem.supervision.vo.report.DailyReportVO;
import com.hazchem.supervision.vo.report.OverviewStatVO;
import com.hazchem.supervision.vo.report.PhaseStatVO;
import com.hazchem.supervision.vo.report.RegionStatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    public Result<Void> generateDailyReport(@RequestBody ReportGenerateDTO generateDTO) {
        reportService.generateDailyReport(generateDTO.getReportDate());
        return Result.success("报表生成成功");
    }

    @GetMapping("/daily/page")
    public Result<PageResult<DailyReportVO>> getDailyReportPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            DailyReportQueryDTO queryDTO) {
        return Result.success(reportService.getDailyReportPage(pageNum, pageSize, queryDTO));
    }

    @GetMapping("/daily/{id}")
    public Result<DailyReportVO> getDailyReportById(@PathVariable Long id) {
        return Result.success(reportService.getDailyReportById(id));
    }

    @GetMapping("/daily/date/{date}")
    public Result<DailyReportVO> getDailyReportByDate(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(reportService.getDailyReportByDate(date));
    }

    @GetMapping("/region")
    public Result<List<RegionStatVO>> getRegionStat(RegionStatQueryDTO queryDTO) {
        return Result.success(reportService.getRegionStat(queryDTO));
    }

    @GetMapping("/phase")
    public Result<List<PhaseStatVO>> getPhaseStat(PhaseStatQueryDTO queryDTO) {
        return Result.success(reportService.getPhaseStat(queryDTO));
    }

    @GetMapping("/overview")
    public Result<OverviewStatVO> getOverviewStat() {
        return Result.success(reportService.getOverviewStat());
    }

    @GetMapping("/export/daily")
    public void exportDailyReport(DailyReportQueryDTO queryDTO, HttpServletResponse response) {
        reportService.exportDailyReport(queryDTO, response);
    }

    @GetMapping("/export/region")
    public void exportRegionStat(RegionStatQueryDTO queryDTO, HttpServletResponse response) {
        reportService.exportRegionStat(queryDTO, response);
    }

    @GetMapping("/export/phase")
    public void exportPhaseStat(PhaseStatQueryDTO queryDTO, HttpServletResponse response) {
        reportService.exportPhaseStat(queryDTO, response);
    }

    @GetMapping("/export/multi-sheet")
    public void exportMultiSheetReport(ReportGenerateDTO generateDTO, HttpServletResponse response) {
        reportService.exportMultiSheetReport(generateDTO, response);
    }

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrendData(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "enterprise") String type) {
        return Result.success(reportService.getTrendData(startDate, endDate, type));
    }
}
