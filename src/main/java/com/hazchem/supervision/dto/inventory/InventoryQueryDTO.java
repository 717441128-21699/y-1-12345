package com.hazchem.supervision.dto.inventory;

import lombok.Data;

@Data
public class InventoryQueryDTO {

    private Long warehouseId;

    private Long chemicalId;

    private String chemicalName;

    private String batchNo;

    private Integer status;
}
