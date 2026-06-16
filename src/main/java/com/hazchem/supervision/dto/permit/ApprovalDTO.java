package com.hazchem.supervision.dto.permit;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalDTO {

    @NotNull(message = "申请ID不能为空")
    private Long applicationId;

    @NotNull(message = "审批部门类型不能为空")
    private Integer deptType;

    @NotNull(message = "审批结果不能为空")
    private Integer approveResult;

    private String approveOpinion;
}
