package com.hazchem.supervision.dto.disposal;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DisposalRecordAddDTO {

    @NotNull(message = "联单ID不能为空")
    private Long manifestId;

    @NotNull(message = "处置单位ID不能为空")
    private Long disposalUnitId;

    private String chemicalName;

    private BigDecimal quantity;

    private String unit;

    private String disposalMethod;

    private LocalDateTime disposalStartTime;

    private LocalDateTime disposalEndTime;

    private String disposalResult;

    private String disposalReport;

    private String operator;

    private String remark;
}
