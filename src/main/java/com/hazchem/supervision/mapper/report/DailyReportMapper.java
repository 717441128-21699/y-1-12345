package com.hazchem.supervision.mapper.report;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.report.DailyReport;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DailyReportMapper extends BaseMapper<DailyReport> {
}
