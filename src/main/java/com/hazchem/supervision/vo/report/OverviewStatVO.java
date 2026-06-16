package com.hazchem.supervision.vo.report;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OverviewStatVO {

    private Integer totalEnterprises;

    private Integer totalPermits;

    private Integer totalWaybills;

    private Integer totalAlerts;

    private Integer pendingAlerts;

    private Integer handledAlerts;

    private BigDecimal alertResponseAvgTime;

    private Integer seriousAlerts;

    private Integer totalDisposals;

    private BigDecimal disposalQuantity;

    private BigDecimal complianceRate;

    private Integer accidentCount;

    private Integer transportInProgress;

    private Integer newEnterprisesToday;

    private Integer newPermitsToday;

    private Integer newWaybillsToday;

    private Integer newAlertsToday;
}
