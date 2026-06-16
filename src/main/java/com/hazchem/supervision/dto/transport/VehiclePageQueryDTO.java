package com.hazchem.supervision.dto.transport;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class VehiclePageQueryDTO extends VehicleQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
