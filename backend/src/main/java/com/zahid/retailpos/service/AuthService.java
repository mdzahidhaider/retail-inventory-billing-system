package com.zahid.retailpos.service;

import com.zahid.retailpos.dto.AuthResponse;
import com.zahid.retailpos.dto.LoginRequest;
import com.zahid.retailpos.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}