package com.hazchem.supervision.entity.vehicle;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("per_personnel")
public class Personnel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String idCard;

    private String phone;

    private Integer type;

    private Long enterpriseId;

    private String qualificationNo;

    private String qualificationType;

    private LocalDate qualificationIssueDate;

    private LocalDate qualificationExpireDate;

    private Integer status;

    private String photo;
}
