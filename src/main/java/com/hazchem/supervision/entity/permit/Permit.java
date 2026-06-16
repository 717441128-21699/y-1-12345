package com.hazchem.supervision.entity.permit;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("per_permit")
public class Permit extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String permitNo;

    private Long applicationId;

    private Long enterpriseId;

    private Integer permitType;

    private String chemicalName;

    private BigDecimal productionScale;

    private BigDecimal storageCapacity;

    private LocalDate issueDate;

    private LocalDate validFrom;

    private LocalDate validTo;

    private String issueDept;

    private String conditions;

    private Integer status;

    private String qrCode;
}
