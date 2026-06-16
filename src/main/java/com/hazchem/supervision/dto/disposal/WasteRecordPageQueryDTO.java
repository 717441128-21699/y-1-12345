package com.hazchem.supervision.dto.disposal;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WasteRecordPageQueryDTO extends WasteRecordQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
