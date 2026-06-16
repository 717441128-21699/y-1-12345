package com.hazchem.supervision.entity.alert;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alert_alert")
public class Alert extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String alertNo;

    private Integer alertType;

    private Integer alertLevel;

    private Integer sourceType;

    private Long sourceId;

    private String title;

    private String content;

    private Long vehicleId;

    private String plateNo;

    private Long waybillId;

    private Long enterpriseId;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String locationDesc;

    private LocalDateTime happenedTime;

    private Integer status;

    private Long handlerId;

    private String handlerName;

    private String handlerDept;

    private LocalDateTime handleTime;

    private String handleResult;

    private Integer handleDuration;

    private Long assignedTeamId;

    private String assignedTeamName;

    private LocalDateTime assignedTime;

    private Integer upgradeCount;

    private LocalDateTime deadlineTime;
}
