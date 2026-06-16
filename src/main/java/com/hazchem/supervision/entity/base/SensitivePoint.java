package com.hazchem.supervision.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_sensitive_point")
public class SensitivePoint extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private Integer type;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private Integer radius;

    private Integer population;

    private String contactPerson;

    private String contactPhone;

    private String description;

    private Integer status;
}
