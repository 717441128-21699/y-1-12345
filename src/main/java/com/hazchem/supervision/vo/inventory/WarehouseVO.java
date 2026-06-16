package com.hazchem.supervision.vo.inventory;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WarehouseVO {

    private Long id;

    private String name;

    private String code;

    private Long enterpriseId;

    private String enterpriseName;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private BigDecimal area;

    private BigDecimal capacity;

    private Integer storageType;

    private String storageTypeName;

    private Integer hazardLevel;

    private String hazardLevelName;

    private String manager;

    private String managerPhone;

    private String fireFacility;

    private Integer status;

    private String statusName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
