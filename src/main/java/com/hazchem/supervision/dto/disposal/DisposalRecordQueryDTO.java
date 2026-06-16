package com.hazchem.supervision.dto.disposal;

import lombok.Data;

@Data
public class DisposalRecordQueryDTO {

    private Long manifestId;

    private Long disposalUnitId;

    private String chemicalName;

    private Integer status;
}
