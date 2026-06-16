package com.hazchem.supervision.vo.alert;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AlertVO extends AlertListVO {

    private String content;

    private Integer sourceType;

    private Long sourceId;

    private Long handlerId;

    private String handlerName;

    private String handlerDept;

    private LocalDateTime handleTime;

    private String handleResult;

    private Integer handleDuration;

    private Integer upgradeCount;

    private LocalDateTime deadlineTime;

    private List<AlertHandleRecordVO> handleRecords;

    private LocalDateTime updateTime;
}
