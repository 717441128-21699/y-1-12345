package com.hazchem.supervision.dto.transport;

import lombok.Data;

@Data
public class WaybillQueryDTO {

    private String waybillNo;

    private Long enterpriseId;

    private Long transporterId;

    private Long planId;

    private String chemicalName;

    private Integer status;

    private String plateNo;

    private String driverName;

    private Integer abnormalFlag;
}
