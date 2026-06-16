package com.hazchem.supervision.entity.transport;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trans_waybill")
public class Waybill extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String waybillNo;

    private Long planId;

    private Long enterpriseId;

    private Long transporterId;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal chemicalQuantity;

    private String chemicalUnit;

    private String unNo;

    private String hazardClass;

    private String originAddress;

    private BigDecimal originLongitude;

    private BigDecimal originLatitude;

    private String destinationAddress;

    private BigDecimal destLongitude;

    private BigDecimal destLatitude;

    private LocalDateTime departureTime;

    private LocalDateTime estimatedArrivalTime;

    private LocalDateTime actualArrivalTime;

    private Long vehicleId;

    private String plateNo;

    private Long driverId;

    private String driverName;

    private String driverQualificationNo;

    private Long escorterId;

    private String escorterName;

    private String escorterQualificationNo;

    private String routePoints;

    private Integer status;

    private Integer abnormalFlag;

    private String abnormalReason;

    private BigDecimal temperatureMin;

    private BigDecimal temperatureMax;

    private BigDecimal pressureMin;

    private BigDecimal pressureMax;

    private String qrCode;
}
