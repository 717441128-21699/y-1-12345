package com.hazchem.supervision.dto.transport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class VehicleAddDTO {

    @NotBlank(message = "车牌号不能为空")
    private String plateNo;

    @NotNull(message = "企业ID不能为空")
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
