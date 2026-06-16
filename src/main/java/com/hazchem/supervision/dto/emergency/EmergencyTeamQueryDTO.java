package com.hazchem.supervision.dto.emergency;

import lombok.Data;

@Data
public class EmergencyTeamQueryDTO {

    private String name;

    private Integer type;

    private Integer status;

    private String regionCode;
}
