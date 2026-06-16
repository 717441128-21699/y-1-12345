package com.hazchem.supervision.dto.disposal;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TransferManifestCreateDTO {

    @NotNull(message = "废弃记录ID不能为空")
    private Long wasteRecordId;

    @NotNull(message = "产生单位ID不能为空")
    private Long generatorId;

    private Long disposalUnitId;

    private Long transporterId;

    private String packageType;

    private String wasteCode;

    private String transportRoute;

    private LocalDate expectedTransportDate;
}
