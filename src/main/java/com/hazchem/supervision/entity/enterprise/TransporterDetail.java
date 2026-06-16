package com.hazchem.supervision.entity.enterprise;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ent_transporter_detail")
public class TransporterDetail extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long enterpriseId;

    private String transportQualification;

    private Integer vehicleCount;

    private Integer driverCount;

    private Integer escorterCount;

    private String transportRoutes;
}
