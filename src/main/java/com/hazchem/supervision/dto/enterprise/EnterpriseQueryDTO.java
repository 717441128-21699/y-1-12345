package com.hazchem.supervision.dto.enterprise;

import lombok.Data;

@Data
public class EnterpriseQueryDTO {

    private String name;

    private Integer type;

    private Integer status;

    private Integer riskLevel;

    private String regionCode;

    private String creditCode;
}
