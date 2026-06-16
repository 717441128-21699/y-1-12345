package com.hazchem.supervision.dto.report;

import lombok.Data;

import java.time.LocalDate;

@Data
public class DailyReportQueryDTO {

    private LocalDate startDate;

    private LocalDate endDate;
}
