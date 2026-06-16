package com.hazchem.supervision.vo.inventory;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class InventoryVO {

    private Long id;

    private Long warehouseId;

    private String warehouseName;

    private Long chemicalId;

    private String chemicalName;

    private String batchNo;

    private BigDecimal quantity;

    private String unit;

    private LocalDate productionDate;

    private LocalDate expireDate;

    private String storageLocation;

    private BigDecimal temperature;

    private LocalDateTime lastCheckTime;

    private Integer status;

    private String statusName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
