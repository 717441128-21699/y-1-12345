package com.hazchem.supervision.vo.disposal;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DisposalRecordVO {

    private Long id;

    private Long manifestId;

    private String manifestNo;

    private Long disposalUnitId;

    private String disposalUnitName;

    private String chemicalName;

    private BigDecimal quantity;

    private String unit;

    private String disposalMethod;

    private LocalDateTime disposalStartTime;

    private LocalDateTime disposalEndTime;

    private String disposalResult;

    private String disposalReport;

    private String operator;

    private Integer status;

    private String statusName;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
