package com.hazchem.supervision.entity.transport;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trans_plan")
public class TransportPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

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

    private String remark;
}
