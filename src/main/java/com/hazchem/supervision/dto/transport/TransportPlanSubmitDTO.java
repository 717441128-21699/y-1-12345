package com.hazchem.supervision.dto.transport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransportPlanSubmitDTO {

    private Long id;

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    @NotNull(message = "运输企业ID不能为空")
    private Long transporterId;

    private Long chemicalId;

    private String chemicalName;

    private BigDecimal chemicalQuantity;

    private String chemicalUnit;

    private String packageType;

    @NotBlank(message = "起运地址不能为空")
    private String originAddress;

    private BigDecimal originLongitude;

    private BigDecimal originLatitude;

    @NotBlank(message = "目的地地址不能为空")
    private String destinationAddress;

    private BigDecimal destLongitude;

    private BigDecimal destLatitude;

    private LocalDateTime plannedDepartureTime;

    private LocalDateTime plannedArrivalTime;

    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;

    @NotNull(message = "驾驶员ID不能为空")
    private Long driverId;

    private Long escorterId;

    private String routePoints;

    private String riskAssessment;

    private String remark;
}
