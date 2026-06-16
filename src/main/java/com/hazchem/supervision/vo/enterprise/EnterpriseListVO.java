package com.hazchem.supervision.vo.enterprise;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EnterpriseListVO {

    private Long id;

    private String name;

    private String creditCode;

    private Integer type;

    private String typeName;

    private String legalPerson;

    private String legalPhone;

    private String contactPerson;

    private String contactPhone;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String regionCode;

    private String regionName;

    private Integer status;

    private Integer riskLevel;

    private String riskLevelName;

    private LocalDateTime createTime;
}
