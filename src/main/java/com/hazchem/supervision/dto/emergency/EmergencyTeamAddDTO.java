package com.hazchem.supervision.dto.emergency;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EmergencyTeamAddDTO {

    @NotBlank(message = "队伍名称不能为空")
    private String name;

    @NotNull(message = "队伍类型不能为空")
    private Integer type;

    private Long deptId;

    private String leader;

    private String phone;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private Integer memberCount;

    private String equipment;

    private String capability;

    private Integer status;
}
