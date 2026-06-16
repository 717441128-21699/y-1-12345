package com.hazchem.supervision.entity.disposal;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dis_disposal_record")
public class DisposalRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long manifestId;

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

    private Integer status;

    private String remark;
}
