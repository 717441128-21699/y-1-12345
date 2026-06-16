package com.hazchem.supervision.entity.system;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String password;

    private String nickname;

    private String realName;

    private String avatar;

    private String email;

    private String phone;

    private Integer gender;

    private Long deptId;

    private Integer status;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;
}
