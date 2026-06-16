package com.hazchem.supervision.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("haz_chemical")
public class Chemical extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String alias;

    private String casNo;

    private String unNo;

    private String hazardClass;

    private String hazardCategory;

    private Integer physicalState;

    private BigDecimal flashPoint;

    private BigDecimal boilingPoint;

    private BigDecimal density;

    private String solubility;

    private String hazardDescription;

    private String storageRequirement;

    private String transportRequirement;

    private String disposalMethod;

    private String emergencyMeasure;

    private Integer status;
}
