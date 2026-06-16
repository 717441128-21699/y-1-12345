package com.hazchem.supervision.vo.report;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PhaseStatVO {

    private Long id;

    private LocalDate statDate;

    private Integer phase;

    private String phaseName;

    private Integer totalCount;

    private Integer compliantCount;

    private BigDecimal complianceRate;

    private Integer incidentCount;

    private BigDecimal avgResponseTime;
}
