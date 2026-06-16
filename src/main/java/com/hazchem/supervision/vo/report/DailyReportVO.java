package com.hazchem.supervision.vo.report;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DailyReportVO {

    private Long id;

    private LocalDate reportDate;

    private Integer totalEnterprises;

    private Integer totalPermits;

    private Integer newPermits;

    private Integer totalWaybills;

    private Integer newWaybills;

    private BigDecimal transportQuantity;

    private Integer totalAlerts;

    private Integer handledAlerts;

    private BigDecimal alertResponseAvgTime;

    private Integer seriousAlerts;

    private Integer totalDisposals;

    private BigDecimal disposalQuantity;

    private BigDecimal complianceRate;

    private Integer accidentCount;

    private LocalDateTime generateTime;
}
