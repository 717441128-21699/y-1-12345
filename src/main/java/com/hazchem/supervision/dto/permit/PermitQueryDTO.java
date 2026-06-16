package com.hazchem.supervision.dto.permit;

import lombok.Data;

@Data
public class PermitQueryDTO {

    private String permitNo;

    private Long enterpriseId;

    private String enterpriseName;

    private Integer permitType;

    private Integer status;

    private String regionCode;
}
