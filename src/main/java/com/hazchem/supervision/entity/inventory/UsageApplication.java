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
@TableName("stk_usage_application")
public class UsageApplication extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String applicationNo;

    private Long enterpriseId;

    private Long warehouseId;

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

    private Long approverId;

    private String approverName;

    private String approveOpinion;

    private LocalDateTime approveTime;

    private BigDecimal actualQuantity;

    private LocalDateTime outboundTime;

    private Long operatorId;

    private String operatorName;
}
