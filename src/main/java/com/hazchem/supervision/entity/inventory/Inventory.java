package com.hazchem.supervision.entity.inventory;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stk_inventory")
public class Inventory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long warehouseId;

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
}
