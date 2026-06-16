package com.hazchem.supervision.dto.inventory;

import lombok.Data;

@Data
public class UsageApplicationQueryDTO {

    private String applicationNo;

    private Long enterpriseId;

    private Long warehouseId;

    private Long applicantId;

    private Long chemicalId;

    private String chemicalName;

    private Integer status;

    private Integer isOverLimit;
}
