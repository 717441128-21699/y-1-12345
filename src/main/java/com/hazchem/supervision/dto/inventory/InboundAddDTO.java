package com.hazchem.supervision.dto.inventory;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InboundAddDTO {

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    private Integer sourceType;

    private Long sourceId;

    private Long chemicalId;

    private String chemicalName;

    private String batchNo;

    @NotNull(message = "入库数量不能为空")
    private BigDecimal quantity;

    private String unit;

    private LocalDate productionDate;

    private LocalDate expireDate;

    private String remark;
}
