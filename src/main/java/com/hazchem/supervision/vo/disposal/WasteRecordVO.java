package com.hazchem.supervision.vo.disposal;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class WasteRecordVO {

    private Long id;

    private String recordNo;

    private Long enterpriseId;

    private String enterpriseName;

    private Long chemicalId;

    private String chemicalName;

    private Integer wasteType;

    private String wasteTypeName;

    private BigDecimal quantity;

    private String unit;

    private String hazardCategory;

    private String wasteDescription;

    private LocalDate generateDate;

    private String storageLocation;

    private Integer status;

    private String statusName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
