package com.hazchem.supervision.dto.inventory;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WarehouseUpdateDTO {

    @NotNull(message = "仓库ID不能为空")
    private Long id;

    private String name;

    private String code;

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
