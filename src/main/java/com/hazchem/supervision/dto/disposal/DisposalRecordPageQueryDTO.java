package com.hazchem.supervision.dto.disposal;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class DisposalRecordPageQueryDTO extends DisposalRecordQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
