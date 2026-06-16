package com.hazchem.supervision.entity.enterprise;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ent_disposal_detail")
public class DisposalDetail extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long enterpriseId;

    private String disposalQualification;

    private String disposalTypes;

    private BigDecimal disposalCapacity;

    private String disposalMethods;
}
