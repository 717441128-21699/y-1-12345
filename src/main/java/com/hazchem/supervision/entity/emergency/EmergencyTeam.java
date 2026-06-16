package com.hazchem.supervision.entity.emergency;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("emg_team")
public class EmergencyTeam extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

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
