package com.hazchem.supervision.dto.inventory;

import lombok.Data;

@Data
public class InboundQueryDTO {

    private String inboundNo;

    private Long warehouseId;

    private Long enterpriseId;

    private Integer sourceType;

    private Long chemicalId;

    private String chemicalName;

    private String batchNo;

    private Integer status;
}
