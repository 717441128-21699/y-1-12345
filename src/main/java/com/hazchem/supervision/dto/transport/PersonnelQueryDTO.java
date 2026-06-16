package com.hazchem.supervision.dto.transport;

import lombok.Data;

@Data
public class PersonnelQueryDTO {

    private String name;

    private String idCard;

    private String phone;

    private Integer type;

    private Long enterpriseId;

    private String qualificationNo;

    private Integer status;
}
