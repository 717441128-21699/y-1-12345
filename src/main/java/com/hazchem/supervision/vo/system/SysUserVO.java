package com.hazchem.supervision.vo.system;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SysUserVO {

    private Long id;

    private String username;

    private String nickname;

    private String realName;

    private String avatar;

    private String email;

    private String phone;

    private Integer gender;

    private Long deptId;

    private String deptName;

    private Integer status;

    private List<Long> roleIds;

    private List<String> roleNames;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private LocalDateTime createTime;
}
