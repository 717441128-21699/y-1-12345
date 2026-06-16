package com.hazchem.supervision.dto.inventory;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UsageApplicationSubmitDTO {

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    private Long warehouseId;

    private String applicantDept;

    private Long chemicalId;

    private String chemicalName;

    @NotNull(message = "申请数量不能为空")
    private BigDecimal applyQuantity;

    private String unit;

    private String usagePurpose;

    private LocalDate usageDate;
}
