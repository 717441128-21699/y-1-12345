package com.hazchem.supervision.dto.transport;

import lombok.Data;

@Data
public class VehicleQueryDTO {

    private String plateNo;

    private Long enterpriseId;

    private String vehicleType;

    private Integer status;

    private String deviceNo;
}
