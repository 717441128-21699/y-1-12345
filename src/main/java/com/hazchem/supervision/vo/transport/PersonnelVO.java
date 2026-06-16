package com.hazchem.supervision.vo.transport;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PersonnelVO {

    private Long id;

    private String name;

    private String idCard;

    private String phone;

    private Integer type;

    private String typeName;

    private Long enterpriseId;

    private String qualificationNo;

    private String qualificationType;

    private LocalDate qualificationIssueDate;

    private LocalDate qualificationExpireDate;

    private Integer status;

    private String statusName;

    private String photo;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
