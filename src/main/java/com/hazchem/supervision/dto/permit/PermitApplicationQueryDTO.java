package com.hazchem.supervision.dto.permit;

import lombok.Data;

@Data
public class PermitApplicationQueryDTO {

    private String applicationNo;

    private Long enterpriseId;

    private String enterpriseName;

    private Integer permitType;

    private Integer status;

    private Integer riskLevel;

    private String regionCode;
}
