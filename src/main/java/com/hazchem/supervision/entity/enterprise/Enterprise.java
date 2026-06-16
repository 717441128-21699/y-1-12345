package com.hazchem.supervision.entity.enterprise;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ent_enterprise")
public class Enterprise extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String creditCode;

    private Integer type;

    private String legalPerson;

    private String legalPhone;

    private String contactPerson;

    private String contactPhone;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String regionCode;

    private String regionName;

    private BigDecimal area;

    private Integer scale;

    private String industryType;

    private String businessScope;

    private LocalDate registerDate;

    private Integer status;

    private Integer riskLevel;

    private String safetyManager;

    private String safetyManagerPhone;

    private String emergencyManager;

    private String emergencyManagerPhone;
}
