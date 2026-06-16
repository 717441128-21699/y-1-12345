package com.hazchem.supervision.dto.disposal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class WasteRecordAddDTO {

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    private Long chemicalId;

    private String chemicalName;

    @NotNull(message = "废弃类型不能为空")
    private Integer wasteType;

    @NotNull(message = "数量不能为空")
    private BigDecimal quantity;

    @NotBlank(message = "单位不能为空")
    private String unit;

    private String hazardCategory;

    private String wasteDescription;

    @NotNull(message = "产生日期不能为空")
    private LocalDate generateDate;

    private String storageLocation;
}
