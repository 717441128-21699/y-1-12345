package com.hazchem.supervision.entity.report;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("rpt_phase_stat")
public class PhaseStat implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private LocalDate statDate;

    private Integer phase;

    private String phaseName;

    private Integer totalCount;

    private Integer compliantCount;

    private BigDecimal complianceRate;

    private Integer incidentCount;

    private BigDecimal avgResponseTime;

    private LocalDateTime createTime;
}
