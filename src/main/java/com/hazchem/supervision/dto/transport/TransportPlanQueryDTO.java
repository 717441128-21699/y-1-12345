package com.hazchem.supervision.dto.transport;

import lombok.Data;

@Data
public class TransportPlanQueryDTO {

    private String planNo;

    private Long enterpriseId;

    private Long transporterId;

    private String chemicalName;

    private Integer status;

    private String plateNo;

    private String driverName;
}
