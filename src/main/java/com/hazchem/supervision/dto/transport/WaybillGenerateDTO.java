package com.hazchem.supervision.dto.transport;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WaybillGenerateDTO {

    @NotNull(message = "运输计划ID不能为空")
    private Long planId;
}
