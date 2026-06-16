package com.hazchem.supervision.service.impl;

import com.hazchem.supervision.dto.auth.LoginDTO;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.security.LoginUser;
import com.hazchem.supervision.service.AuthService;
import com.hazchem.supervision.util.JwtUtil;
import com.hazchem.supervision.vo.auth.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword()));
        } catch (Exception e) {
            throw new BusinessException("用户名或密码错误");
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();

        String token = jwtUtil.generateToken(loginUser.getUserId(), loginUser.getUsername());

        return new LoginVO(
                token,
                loginUser.getUserId(),
                loginUser.getUsername(),
                loginUser.getRealName(),
                loginUser.getAvatar(),
                loginUser.getRoles(),
                loginUser.getPermissions()
        );
    }

    @Override
    public void logout() {
        SecurityContextHolder.clearContext();
    }

    @Override
    public LoginVO getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            throw new BusinessException("用户未登录");
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();

        return new LoginVO(
                null,
                loginUser.getUserId(),
                loginUser.getUsername(),
                loginUser.getRealName(),
                loginUser.getAvatar(),
                loginUser.getRoles(),
                loginUser.getPermissions()
        );
    }
}
