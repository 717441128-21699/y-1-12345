package com.hazchem.supervision.entity.permit;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("per_approval_record")
public class ApprovalRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long applicationId;

    private Integer step;

    private Integer deptType;

    private Long deptId;

    private String deptName;

    private Long approverId;

    private String approverName;

    private Integer approveResult;

    private String approveOpinion;

    private LocalDateTime approveTime;

    private LocalDateTime deadlineTime;

    private Integer isReminded;

    private Integer remindCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
