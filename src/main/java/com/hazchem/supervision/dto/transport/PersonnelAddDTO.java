package com.hazchem.supervision.dto.transport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PersonnelAddDTO {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    private String phone;

    @NotNull(message = "人员类型不能为空")
    private Integer type;

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    private String qualificationNo;

    private String qualificationType;

    private LocalDate qualificationIssueDate;

    private LocalDate qualificationExpireDate;

    private Integer status;

    private String photo;
}
