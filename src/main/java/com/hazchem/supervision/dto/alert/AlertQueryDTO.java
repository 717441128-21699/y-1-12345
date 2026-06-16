package com.hazchem.supervision.dto.alert;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AlertQueryDTO {

    private String alertNo;

    private Integer alertType;

    private Integer alertLevel;

    private Integer status;

    private Long vehicleId;

    private String plateNo;

    private Long waybillId;

    private Long enterpriseId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
