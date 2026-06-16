package com.hazchem.supervision.dto.report;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ReportGenerateDTO {

    private LocalDate reportDate;

    private Integer reportType;
}
