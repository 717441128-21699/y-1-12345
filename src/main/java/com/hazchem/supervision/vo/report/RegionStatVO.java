package com.hazchem.supervision.vo.report;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RegionStatVO {

    private Long id;

    private LocalDate statDate;

    private String regionCode;

    private String regionName;

    private Integer enterpriseCount;

    private Integer permitCount;

    private Integer waybillCount;

    private BigDecimal transportQuantity;

    private Integer alertCount;

    private Integer seriousAlertCount;

    private Integer disposalCount;

    private BigDecimal disposalQuantity;

    private BigDecimal complianceRate;

    private Integer accidentCount;
}
