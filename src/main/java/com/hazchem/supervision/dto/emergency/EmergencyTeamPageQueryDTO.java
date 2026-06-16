package com.hazchem.supervision.dto.emergency;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EmergencyTeamPageQueryDTO extends EmergencyTeamQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
