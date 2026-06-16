package com.hazchem.supervision.vo.transport;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransportPlanListVO {

    private Long id;

    private String planNo;

    private Long enterpriseId;

    private Long transporterId;

    private String chemicalName;

    private BigDecimal chemicalQuantity;

    private String chemicalUnit;

    private String originAddress;

    private String destinationAddress;

    private LocalDateTime plannedDepartureTime;

    private LocalDateTime plannedArrivalTime;

    private String plateNo;

    private String driverName;

    private String escorterName;

    private BigDecimal routeDistance;

    private Integer status;

    private String statusName;

    private LocalDateTime createTime;
}
