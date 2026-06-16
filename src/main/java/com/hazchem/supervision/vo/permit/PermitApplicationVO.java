package com.hazchem.supervision.vo.permit;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PermitApplicationVO {

    private Long id;

    private String applicationNo;

    private Long enterpriseId;

    private String enterpriseName;

    private Integer permitType;

    private String permitTypeName;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal productionScale;

    private BigDecimal storageCapacity;

    private String processDescription;

    private String safetyEvaluationReport;

    private String environmentalReport;

    private String fireSafetyReport;

    private Integer riskLevel;

    private String riskLevelName;

    private BigDecimal riskScore;

    private String riskFactor;

    private String recommendedConditions;

    private Integer status;

    private String statusName;

    private Integer currentStep;

    private LocalDateTime submitTime;

    private LocalDateTime approveTime;

    private LocalDate validFrom;

    private LocalDate validTo;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private List<ApprovalRecordVO> approvalRecords;
}
