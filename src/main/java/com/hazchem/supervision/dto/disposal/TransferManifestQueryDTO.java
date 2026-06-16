package com.hazchem.supervision.dto.disposal;

import lombok.Data;

@Data
public class TransferManifestQueryDTO {

    private String manifestNo;

    private Long generatorId;

    private Long disposalUnitId;

    private Long transporterId;

    private String chemicalName;

    private Integer status;
}
