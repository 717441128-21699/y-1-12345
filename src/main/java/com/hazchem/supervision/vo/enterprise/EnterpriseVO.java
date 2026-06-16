package com.hazchem.supervision.vo.enterprise;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EnterpriseVO {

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

    private BigDecimal area;

    private Integer scale;

    private String industryType;

    private String businessScope;

    private LocalDate registerDate;

    private Integer status;

    private String statusName;

    private Integer riskLevel;

    private String riskLevelName;

    private String safetyManager;

    private String safetyManagerPhone;

    private String emergencyManager;

    private String emergencyManagerPhone;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private ProducerDetailVO producerDetail;

    private TransporterDetailVO transporterDetail;

    private ConsumerDetailVO consumerDetail;

    private DisposalDetailVO disposalDetail;

    @Data
    public static class ProducerDetailVO {
        private Long id;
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
    public static class TransporterDetailVO {
        private Long id;
        private String transportQualification;
        private Integer vehicleCount;
        private Integer driverCount;
        private Integer escorterCount;
        private String transportRoutes;
    }

    @Data
    public static class ConsumerDetailVO {
        private Long id;
        private String useCategory;
        private BigDecimal annualUsage;
        private BigDecimal maxStorage;
        private String storageLocation;
    }

    @Data
    public static class DisposalDetailVO {
        private Long id;
        private String disposalQualification;
        private String disposalTypes;
        private BigDecimal disposalCapacity;
        private String disposalMethods;
    }
}
