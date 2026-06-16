package com.hazchem.supervision.dto.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WarehouseAddDTO {

    @NotBlank(message = "仓库名称不能为空")
    private String name;

    private String code;

    @NotNull(message = "企业ID不能为空")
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
