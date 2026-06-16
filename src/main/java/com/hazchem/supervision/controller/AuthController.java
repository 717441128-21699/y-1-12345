package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.auth.LoginDTO;
import com.hazchem.supervision.service.AuthService;
import com.hazchem.supervision.vo.auth.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(authService.login(loginDTO));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @GetMapping("/info")
    public Result<LoginVO> getUserInfo() {
        return Result.success(authService.getUserInfo());
    }
}
