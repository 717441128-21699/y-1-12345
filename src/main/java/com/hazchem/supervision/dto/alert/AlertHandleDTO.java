package com.hazchem.supervision.dto.alert;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AlertHandleDTO {

    @NotNull(message = "告警ID不能为空")
    private Long alertId;

    private String handleResult;

    private String description;
}
