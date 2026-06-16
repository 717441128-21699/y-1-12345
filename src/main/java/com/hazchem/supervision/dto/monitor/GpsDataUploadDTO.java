package com.hazchem.supervision.dto.monitor;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GpsDataUploadDTO {

    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;

    private String plateNo;

    private Long waybillId;

    @NotNull(message = "经度不能为空")
    private BigDecimal longitude;

    @NotNull(message = "纬度不能为空")
    private BigDecimal latitude;

    private BigDecimal speed;

    private Integer direction;

    private BigDecimal altitude;

    private BigDecimal temperature;

    private BigDecimal pressure;

    private BigDecimal liquidLevel;

    private Integer status;

    @NotNull(message = "采集时间不能为空")
    private LocalDateTime collectTime;
}
