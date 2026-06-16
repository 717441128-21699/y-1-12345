package com.hazchem.supervision.service;

import com.hazchem.supervision.dto.auth.LoginDTO;
import com.hazchem.supervision.vo.auth.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO loginDTO);

    void logout();

    LoginVO getUserInfo();
}
