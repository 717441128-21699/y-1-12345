package com.hazchem.supervision.vo.inventory;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UsageApplicationVO {

    private Long id;

    private String applicationNo;

    private Long enterpriseId;

    private String enterpriseName;

    private Long warehouseId;

    private String warehouseName;

    private Long applicantId;

    private String applicantName;

    private String applicantDept;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal applyQuantity;

    private String unit;

    private String usagePurpose;

    private LocalDate usageDate;

    private BigDecimal historicalAvgUsage;

    private BigDecimal currentInventory;

    private Integer isOverLimit;

    private String limitReason;

    private Integer status;

    private String statusName;

    private Long approverId;

    private String approverName;

    private String approveOpinion;

    private LocalDateTime approveTime;

    private BigDecimal actualQuantity;

    private LocalDateTime outboundTime;

    private Long operatorId;

    private String operatorName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
