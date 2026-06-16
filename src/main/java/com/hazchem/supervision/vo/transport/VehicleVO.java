package com.hazchem.supervision.vo.transport;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class VehicleVO {

    private Long id;

    private String plateNo;

    private Long enterpriseId;

    private String vehicleType;

    private BigDecimal tonnage;

    private BigDecimal tankVolume;

    private String tankMaterial;

    private String transportItems;

    private String deviceNo;

    private Integer status;

    private String statusName;

    private LocalDate insuranceExpire;

    private LocalDate inspectionExpire;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
