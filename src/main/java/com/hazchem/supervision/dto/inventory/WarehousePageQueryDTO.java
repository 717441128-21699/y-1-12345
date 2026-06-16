package com.hazchem.supervision.dto.inventory;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WarehousePageQueryDTO extends WarehouseQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
