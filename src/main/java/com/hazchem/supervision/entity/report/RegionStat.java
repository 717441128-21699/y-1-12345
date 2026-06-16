package com.hazchem.supervision.entity.report;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("rpt_region_stat")
public class RegionStat implements Serializable {

    private static final long serialVersionUID = 1L;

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

    private LocalDateTime createTime;
}
