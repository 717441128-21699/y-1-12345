package com.hazchem.supervision.vo.transport;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransportPlanVO {

    private Long id;

    private String planNo;

    private Long enterpriseId;

    private Long transporterId;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal chemicalQuantity;

    private String chemicalUnit;

    private String packageType;

    private String originAddress;

    private BigDecimal originLongitude;

    private BigDecimal originLatitude;

    private String destinationAddress;

    private BigDecimal destLongitude;

    private BigDecimal destLatitude;

    private LocalDateTime plannedDepartureTime;

    private LocalDateTime plannedArrivalTime;

    private Long vehicleId;

    private String plateNo;

    private Long driverId;

    private String driverName;

    private Long escorterId;

    private String escorterName;

    private String routePoints;

    private BigDecimal routeDistance;

    private Integer routeDuration;

    private String riskAssessment;

    private Integer status;

    private String statusName;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
