package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.dto.request.LoginRequest;
import com.law.education.dto.request.RegisterRequest;
import com.law.education.dto.request.SendEmailCodeRequest;
import com.law.education.service.AuthService;
import com.law.education.vo.EmailCodeResponse;
import com.law.education.vo.LoginResponse;
import com.law.education.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/email-code")
    public ApiResponse<EmailCodeResponse> sendEmailCode(@Valid @RequestBody SendEmailCodeRequest request) {
        return ApiResponse.success(authService.sendEmailCode(request.getEmail()));
    }

    @PostMapping("/register")
    public ApiResponse<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }
}
