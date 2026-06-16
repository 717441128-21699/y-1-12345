package com.hazchem.supervision.entity.permit;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("per_permit_application")
public class PermitApplication extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String applicationNo;

    private Long enterpriseId;

    private Integer permitType;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal productionScale;

    private BigDecimal storageCapacity;

    private String processDescription;

    private String safetyEvaluationReport;

    private String environmentalReport;

    private String fireSafetyReport;

    private Integer riskLevel;

    private BigDecimal riskScore;

    private String riskFactor;

    private String recommendedConditions;

    private Integer status;

    private Integer currentStep;

    private LocalDateTime submitTime;

    private LocalDateTime approveTime;

    private LocalDate validFrom;

    private LocalDate validTo;

    private String remark;
}
