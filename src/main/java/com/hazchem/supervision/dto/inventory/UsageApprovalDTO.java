package com.hazchem.supervision.dto.inventory;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UsageApprovalDTO {

    @NotNull(message = "申请ID不能为空")
    private Long applicationId;

    private String approveOpinion;
}
