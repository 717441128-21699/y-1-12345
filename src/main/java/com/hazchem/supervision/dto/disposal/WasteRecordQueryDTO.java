package com.hazchem.supervision.dto.disposal;

import lombok.Data;

@Data
public class WasteRecordQueryDTO {

    private String recordNo;

    private Long enterpriseId;

    private String chemicalName;

    private Integer wasteType;

    private Integer status;
}
