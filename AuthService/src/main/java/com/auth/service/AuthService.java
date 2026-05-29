package com.auth.service;

import com.auth.dto.*;
import com.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {

        System.out.println("FULL REQUEST: " + request);
        System.out.println("USERNAME: " + request.getUsername());
        System.out.println("PASSWORD: " + request.getPassword());

        if (request.getUsername() == null || request.getPassword() == null) {
            throw new RuntimeException("❌ Username or Password is NULL");
        }

        String token = jwtUtil.generateToken(request.getUsername());

        return new LoginResponse(token, "Login Successful");
    }
}