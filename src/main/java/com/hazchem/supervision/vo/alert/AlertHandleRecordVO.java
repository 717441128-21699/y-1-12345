package com.hazchem.supervision.vo.alert;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AlertHandleRecordVO {

    private Long id;

    private Long alertId;

    private Long handlerId;

    private String handlerName;

    private String handlerDept;

    private Integer action;

    private String actionName;

    private String description;

    private LocalDateTime createTime;
}
