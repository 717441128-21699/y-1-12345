package com.hazchem.supervision.vo.disposal;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TransferManifestListVO {

    private Long id;

    private String manifestNo;

    private Long wasteRecordId;

    private String generatorName;

    private String disposalUnitName;

    private String transporterName;

    private String chemicalName;

    private BigDecimal quantity;

    private String unit;

    private LocalDate expectedTransportDate;

    private Integer status;

    private String statusName;

    private LocalDateTime createTime;
}
