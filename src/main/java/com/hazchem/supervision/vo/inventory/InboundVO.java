package com.hazchem.supervision.vo.inventory;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class InboundVO {

    private Long id;

    private String inboundNo;

    private Long warehouseId;

    private String warehouseName;

    private Long enterpriseId;

    private String enterpriseName;

    private Integer sourceType;

    private String sourceTypeName;

    private Long sourceId;

    private Long chemicalId;

    private String chemicalName;

    private String batchNo;

    private BigDecimal quantity;

    private String unit;

    private LocalDate productionDate;

    private LocalDate expireDate;

    private Long operatorId;

    private String operatorName;

    private LocalDateTime inboundTime;

    private Integer status;

    private String statusName;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
