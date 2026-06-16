package com.hazchem.supervision.vo.transport;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WaybillListVO {

    private Long id;

    private String waybillNo;

    private Long planId;

    private Long enterpriseId;

    private Long transporterId;

    private String chemicalName;

    private BigDecimal chemicalQuantity;

    private String chemicalUnit;

    private String originAddress;

    private String destinationAddress;

    private LocalDateTime departureTime;

    private LocalDateTime estimatedArrivalTime;

    private String plateNo;

    private String driverName;

    private String escorterName;

    private Integer status;

    private String statusName;

    private Integer abnormalFlag;

    private String abnormalReason;

    private LocalDateTime createTime;
}
