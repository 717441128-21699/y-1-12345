package com.hazchem.supervision.vo.emergency;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EmergencyTeamVO {

    private Long id;

    private String name;

    private Integer type;

    private String typeName;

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

    private String statusName;

    private BigDecimal distance;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
