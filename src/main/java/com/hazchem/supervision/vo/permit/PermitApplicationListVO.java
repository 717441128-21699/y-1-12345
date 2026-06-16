package com.hazchem.supervision.vo.permit;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PermitApplicationListVO {

    private Long id;

    private String applicationNo;

    private Long enterpriseId;

    private String enterpriseName;

    private Integer permitType;

    private String permitTypeName;

    private String chemicalName;

    private Integer status;

    private String statusName;

    private Integer riskLevel;

    private String riskLevelName;

    private BigDecimal riskScore;

    private Integer currentStep;

    private LocalDateTime submitTime;

    private LocalDateTime createTime;
}
