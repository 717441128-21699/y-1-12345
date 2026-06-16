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
@TableName("stk_inbound")
public class Inbound extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String inboundNo;

    private Long warehouseId;

    private Long enterpriseId;

    private Integer sourceType;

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

    private String remark;
}
