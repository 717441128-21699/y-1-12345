package com.hazchem.supervision.dto.inventory;

import lombok.Data;

@Data
public class WarehouseQueryDTO {

    private String name;

    private String code;

    private Long enterpriseId;

    private Integer storageType;

    private Integer hazardLevel;

    private Integer status;
}
