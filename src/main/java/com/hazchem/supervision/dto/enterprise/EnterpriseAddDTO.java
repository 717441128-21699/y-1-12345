package com.hazchem.supervision.dto.enterprise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EnterpriseAddDTO {

    @NotBlank(message = "企业名称不能为空")
    private String name;

    private String creditCode;

    @NotNull(message = "企业类型不能为空")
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

    private ProducerDetailDTO producerDetail;

    private TransporterDetailDTO transporterDetail;

    private ConsumerDetailDTO consumerDetail;

    private DisposalDetailDTO disposalDetail;

    @Data
    public static class ProducerDetailDTO {
        private String processType;
        private String productionScale;
        private BigDecimal storageCapacity;
        private String storageUnit;
        private Integer majorHazardSource;
        private Integer majorHazardLevel;
        private Integer safetyStandardLevel;
        private String processEquipment;
    }

    @Data
    public static class TransporterDetailDTO {
        private String transportQualification;
        private Integer vehicleCount;
        private Integer driverCount;
        private Integer escorterCount;
        private String transportRoutes;
    }

    @Data
    public static class ConsumerDetailDTO {
        private String useCategory;
        private BigDecimal annualUsage;
        private BigDecimal maxStorage;
        private String storageLocation;
    }

    @Data
    public static class DisposalDetailDTO {
        private String disposalQualification;
        private String disposalTypes;
        private BigDecimal disposalCapacity;
        private String disposalMethods;
    }
}
