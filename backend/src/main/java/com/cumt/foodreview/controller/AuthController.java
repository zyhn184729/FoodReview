package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.config.LoginRequired;
import com.cumt.foodreview.dto.AuthResponse;
import com.cumt.foodreview.dto.ForgotPasswordVerifyRequest;
import com.cumt.foodreview.dto.LoginRequest;
import com.cumt.foodreview.dto.RegisterRequest;
import com.cumt.foodreview.dto.ResetPasswordRequest;
import com.cumt.foodreview.dto.ResetTokenResponse;
import com.cumt.foodreview.dto.UserVO;
import com.cumt.foodreview.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "注册普通用户")
    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request, false));
    }

    @Operation(summary = "忘记密码第一步：验证密保问题与密保码")
    @PostMapping("/forgot/verify")
    public ApiResponse<ResetTokenResponse> verifySecurity(
            @Valid @RequestBody ForgotPasswordVerifyRequest request) {
        return ApiResponse.ok(authService.verifySecurity(request));
    }

    @Operation(summary = "忘记密码第二步：使用重置凭证设置新密码")
    @PostMapping("/forgot/reset")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ApiResponse.ok();
    }

    @Operation(summary = "退出登录（客户端丢弃 JWT 即可）")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok();
    }

    @Operation(summary = "获取当前登录用户")
    @LoginRequired
    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.ok(authService.me(com.cumt.foodreview.common.UserContext.requireUid()));
    }
}
