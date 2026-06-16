package com.hazchem.supervision.entity.report;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("rpt_daily")
public class DailyReport implements Serializable {

    private static final long serialVersionUID = 1L;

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
