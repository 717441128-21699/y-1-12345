package com.hazchem.supervision.dto.inventory;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OutboundAddDTO {

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    private Integer sourceType;

    private Long sourceId;

    private Long chemicalId;

    private String chemicalName;

    private String batchNo;

    @NotNull(message = "出库数量不能为空")
    private BigDecimal quantity;

    private String unit;

    private String receiver;

    private String receiverPhone;

    private String remark;
}
