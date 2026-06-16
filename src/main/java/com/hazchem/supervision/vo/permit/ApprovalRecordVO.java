package com.hazchem.supervision.vo.permit;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApprovalRecordVO {

    private Long id;

    private Long applicationId;

    private Integer step;

    private Integer deptType;

    private String deptTypeName;

    private Long deptId;

    private String deptName;

    private Long approverId;

    private String approverName;

    private Integer approveResult;

    private String approveResultName;

    private String approveOpinion;

    private LocalDateTime approveTime;

    private LocalDateTime deadlineTime;

    private LocalDateTime createTime;
}
