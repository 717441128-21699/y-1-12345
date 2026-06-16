package com.hazchem.supervision.entity.vehicle;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("veh_vehicle")
public class Vehicle extends BaseEntity {

    private static final long serialVersionUID = 1L;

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

    private LocalDate insuranceExpire;

    private LocalDate inspectionExpire;
}
