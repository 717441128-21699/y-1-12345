package com.hazchem.supervision.vo.alert;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AlertListVO {

    private Long id;

    private String alertNo;

    private Integer alertType;

    private String alertTypeName;

    private Integer alertLevel;

    private String alertLevelName;

    private String title;

    private Long vehicleId;

    private String plateNo;

    private Long waybillId;

    private Long enterpriseId;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String locationDesc;

    private LocalDateTime happenedTime;

    private Integer status;

    private String statusName;

    private Long assignedTeamId;

    private String assignedTeamName;

    private LocalDateTime assignedTime;

    private LocalDateTime createTime;
}
