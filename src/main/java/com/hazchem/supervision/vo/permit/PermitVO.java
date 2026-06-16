package com.hazchem.supervision.vo.permit;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PermitVO {

    private Long id;

    private String permitNo;

    private Long applicationId;

    private Long enterpriseId;

    private String enterpriseName;

    private Integer permitType;

    private String permitTypeName;

    private String chemicalName;

    private BigDecimal productionScale;

    private BigDecimal storageCapacity;

    private LocalDate issueDate;

    private LocalDate validFrom;

    private LocalDate validTo;

    private String issueDept;

    private String conditions;

    private Integer status;

    private String statusName;

    private String qrCode;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
