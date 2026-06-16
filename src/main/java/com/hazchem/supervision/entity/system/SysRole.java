package com.hazchem.supervision.entity.system;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String code;

    private Integer sort;

    private Integer status;

    private Integer dataScope;

    private String remark;
}
