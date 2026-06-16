package com.hazchem.supervision.dto.alert;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AlertAssignDTO {

    @NotNull(message = "告警ID不能为空")
    private Long alertId;

    @NotNull(message = "应急队伍ID不能为空")
    private Long teamId;

    private String description;
}
