package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.service.SysUserService;
import com.hazchem.supervision.vo.system.SysUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(sysUserService.getById(id));
    }

    @GetMapping("/page")
    public Result<PageResult<SysUserVO>> pageList(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId) {
        return Result.success(sysUserService.pageList(pageNum, pageSize, username, phone, status, deptId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody SysUser user, @RequestParam(required = false) List<Long> roleIds) {
        sysUserService.add(user, roleIds);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SysUser user, @RequestParam(required = false) List<Long> roleIds) {
        sysUserService.update(user, roleIds);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        sysUserService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/reset-password")
    public Result<Void> resetPassword(@RequestParam Long id, @RequestParam String newPassword) {
        sysUserService.resetPassword(id, newPassword);
        return Result.success();
    }
}
