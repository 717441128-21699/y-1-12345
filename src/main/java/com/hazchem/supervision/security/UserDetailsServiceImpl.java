package com.hazchem.supervision.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hazchem.supervision.entity.system.SysMenu;
import com.hazchem.supervision.entity.system.SysRole;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.mapper.system.SysMenuMapper;
import com.hazchem.supervision.mapper.system.SysRoleMapper;
import com.hazchem.supervision.mapper.system.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));

        if (user == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new UsernameNotFoundException("账号已禁用");
        }

        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(user.getId());
        List<String> roleCodes = roles.stream().map(SysRole::getCode).collect(Collectors.toList());

        List<String> permissions = new ArrayList<>();
        if (roleCodes.contains("admin")) {
            permissions.add("*:*:*");
        } else {
            List<SysMenu> menus = sysMenuMapper.selectMenusByUserId(user.getId());
            permissions = menus.stream()
                    .filter(m -> m.getPerms() != null && !m.getPerms().isEmpty())
                    .map(SysMenu::getPerms)
                    .collect(Collectors.toList());
        }

        return new LoginUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getRealName(),
                user.getAvatar(),
                user.getDeptId(),
                roleCodes,
                permissions,
                null
        );
    }
}
