package com.hazchem.supervision.vo.monitor;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GpsDataVO {

    private Long id;

    private Long vehicleId;

    private String plateNo;

    private Long waybillId;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private BigDecimal speed;

    private Integer direction;

    private BigDecimal altitude;

    private BigDecimal temperature;

    private BigDecimal pressure;

    private BigDecimal liquidLevel;

    private Integer status;

    private LocalDateTime collectTime;

    private LocalDateTime createTime;
}
