package com.hazchem.supervision.dto.enterprise;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EnterpriseUpdateDTO {

    @NotNull(message = "企业ID不能为空")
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

    private EnterpriseAddDTO.ProducerDetailDTO producerDetail;

    private EnterpriseAddDTO.TransporterDetailDTO transporterDetail;

    private EnterpriseAddDTO.ConsumerDetailDTO consumerDetail;

    private EnterpriseAddDTO.DisposalDetailDTO disposalDetail;
}
