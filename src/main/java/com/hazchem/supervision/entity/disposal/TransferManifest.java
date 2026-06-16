package com.hazchem.supervision.entity.disposal;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dis_transfer_manifest")
public class TransferManifest extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String manifestNo;

    private Long wasteRecordId;

    private Long generatorId;

    private String generatorName;

    private Long disposalUnitId;

    private String disposalUnitName;

    private Long transporterId;

    private String transporterName;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal quantity;

    private String unit;

    private String packageType;

    private String wasteCategory;

    private String wasteCode;

    private String transportRoute;

    private LocalDate expectedTransportDate;

    private LocalDateTime actualDepartureTime;

    private LocalDateTime actualArrivalTime;

    private String transporterSign;

    private LocalDateTime transporterSignTime;

    private String receiverSign;

    private LocalDateTime receiverSignTime;

    private Integer status;
}
