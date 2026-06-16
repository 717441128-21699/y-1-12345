package com.hazchem.supervision.dto.permit;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PermitApplicationSubmitDTO {

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    @NotNull(message = "许可类型不能为空")
    private Integer permitType;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal productionScale;

    private BigDecimal storageCapacity;

    private String processDescription;

    private String safetyEvaluationReport;

    private String environmentalReport;

    private String fireSafetyReport;

    private Integer processRiskScore;

    private Integer storageRiskScore;

    private Integer sensitivePointRiskScore;

    private LocalDate validFrom;

    private LocalDate validTo;

    private String remark;
}
