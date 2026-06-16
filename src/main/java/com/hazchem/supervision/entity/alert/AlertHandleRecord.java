package com.hazchem.supervision.entity.alert;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("alert_handle_record")
public class AlertHandleRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long alertId;

    private Long handlerId;

    private String handlerName;

    private String handlerDept;

    private Integer action;

    private String description;

    private LocalDateTime createTime;
}
