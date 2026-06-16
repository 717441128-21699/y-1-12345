package com.hazchem.supervision.dto.inventory;

import lombok.Data;

@Data
public class OutboundQueryDTO {

    private String outboundNo;

    private Long warehouseId;

    private Long enterpriseId;

    private Integer sourceType;

    private Long chemicalId;

    private String chemicalName;

    private String batchNo;

    private Integer status;
}
