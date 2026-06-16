package com.hazchem.supervision.entity.monitor;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("mon_gps_data")
public class GpsData implements Serializable {

    private static final long serialVersionUID = 1L;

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
