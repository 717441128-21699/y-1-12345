package com.hazchem.supervision.vo.inventory;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OutboundVO {

    private Long id;

    private String outboundNo;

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

    private String receiver;

    private String receiverPhone;

    private Long operatorId;

    private String operatorName;

    private LocalDateTime outboundTime;

    private Integer status;

    private String statusName;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
