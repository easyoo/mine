package com.mine.safety.service.special;

import com.mine.safety.dto.LoginRequest;
import com.mine.safety.dto.LoginResponse;
import com.mine.safety.dto.RegisterRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    void register(RegisterRequest request);
}
