package com.hazchem.supervision.dto.disposal;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class WasteRecordUpdateDTO {

    @NotNull(message = "记录ID不能为空")
    private Long id;

    private Long chemicalId;

    private String chemicalName;

    private Integer wasteType;

    private BigDecimal quantity;

    private String unit;

    private String hazardCategory;

    private String wasteDescription;

    private LocalDate generateDate;

    private String storageLocation;

    private Integer status;
}
