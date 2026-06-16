package com.hazchem.supervision.dto.inventory;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryPageQueryDTO extends InventoryQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
