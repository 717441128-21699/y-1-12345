package com.hazchem.supervision.entity.enterprise;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ent_consumer_detail")
public class ConsumerDetail extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long enterpriseId;

    private String useCategory;

    private BigDecimal annualUsage;

    private BigDecimal maxStorage;

    private String storageLocation;
}
