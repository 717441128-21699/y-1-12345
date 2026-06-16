package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.report.DailyReportQueryDTO;
import com.hazchem.supervision.dto.report.PhaseStatQueryDTO;
import com.hazchem.supervision.dto.report.RegionStatQueryDTO;
import com.hazchem.supervision.dto.report.ReportGenerateDTO;
import com.hazchem.supervision.vo.report.DailyReportVO;
import com.hazchem.supervision.vo.report.OverviewStatVO;
import com.hazchem.supervision.vo.report.PhaseStatVO;
import com.hazchem.supervision.vo.report.RegionStatVO;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {

    void generateDailyReport(LocalDate reportDate);

    PageResult<DailyReportVO> getDailyReportPage(Integer pageNum, Integer pageSize, DailyReportQueryDTO queryDTO);

    DailyReportVO getDailyReportById(Long id);

    DailyReportVO getDailyReportByDate(LocalDate reportDate);

    List<RegionStatVO> getRegionStat(RegionStatQueryDTO queryDTO);

    List<PhaseStatVO> getPhaseStat(PhaseStatQueryDTO queryDTO);

    OverviewStatVO getOverviewStat();

    void exportDailyReport(DailyReportQueryDTO queryDTO, HttpServletResponse response);

    void exportRegionStat(RegionStatQueryDTO queryDTO, HttpServletResponse response);

    void exportPhaseStat(PhaseStatQueryDTO queryDTO, HttpServletResponse response);

    void exportMultiSheetReport(ReportGenerateDTO generateDTO, HttpServletResponse response);

    List<Map<String, Object>> getTrendData(LocalDate startDate, LocalDate endDate, String type);
}
