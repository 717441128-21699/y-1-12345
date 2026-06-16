package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.vo.system.SysUserVO;

import java.util.List;

public interface SysUserService {

    SysUser getById(Long id);

    PageResult<SysUserVO> pageList(Long pageNum, Long pageSize, String username, String phone, Integer status, Long deptId);

    void add(SysUser user, List<Long> roleIds);

    void update(SysUser user, List<Long> roleIds);

    void delete(Long id);

    void updateStatus(Long id, Integer status);

    void resetPassword(Long id, String newPassword);

    List<SysRole> getUserRoles(Long userId);
}
