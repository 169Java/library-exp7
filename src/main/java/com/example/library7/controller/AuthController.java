package com.example.library7.controller;

import com.example.library7.common.ApiResponse;
import com.example.library7.common.LoginUser;
import com.example.library7.dto.LoginRequest;
import com.example.library7.dto.RegisterRequest;
import com.example.library7.service.AuthService;
import com.example.library7.vo.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录签发 JWT，注册读者，退出并获取当前用户。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "01. 认证管理", description = "读者注册、登录（JWT）、退出与当前登录用户")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "登录并获取 JWT", description = "管理员与读者共用登录入口，令牌中携带角色 ADMIN / READER")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                            HttpServletRequest httpRequest) {
        LoginResponse response = authService.login(request.getUsername(), request.getPassword());
        // 页面导航仍使用会话保存登录人，接口鉴权完全依赖 JWT
        LoginUser user = new LoginUser(response.getId(), response.getUsername(),
                response.getName(), response.getRole());
        httpRequest.getSession(true).setAttribute(AuthService.SESSION_KEY, user);
        return ApiResponse.ok(response);
    }

    @PostMapping("/register")
    @Operation(summary = "读者注册")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.ok();
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录", description = "清理服务端会话，前端同时删除本地 JWT")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        authService.logout(request);
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户", description = "优先从 JWT 解析，未登录时返回 data 为 null")
    public ApiResponse<LoginUser> me(HttpServletRequest request) {
        return ApiResponse.ok(authService.current(request));
    }
}
