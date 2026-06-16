package com.hazchem.supervision.entity.enterprise;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ent_producer_detail")
public class ProducerDetail extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long enterpriseId;

    private String processType;

    private String productionScale;

    private BigDecimal storageCapacity;

    private String storageUnit;

    private Integer majorHazardSource;

    private Integer majorHazardLevel;

    private Integer safetyStandardLevel;

    private String processEquipment;
}
