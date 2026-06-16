package com.hazchem.supervision.entity.inventory;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stk_warehouse")
public class Warehouse extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String code;

    private Long enterpriseId;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private BigDecimal area;

    private BigDecimal capacity;

    private Integer storageType;

    private Integer hazardLevel;

    private String manager;

    private String managerPhone;

    private String fireFacility;

    private Integer status;
}
