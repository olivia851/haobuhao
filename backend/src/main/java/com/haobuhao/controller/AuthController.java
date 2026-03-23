package com.haobuhao.controller;

import com.haobuhao.common.Result;
import com.haobuhao.dto.LoginRequest;
import com.haobuhao.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        if (authService.authenticate(request.getUsername(), request.getPassword())) {
            httpRequest.getSession().invalidate();
            httpRequest.getSession(true).setAttribute("username", request.getUsername());
            return Result.ok(Map.of("username", request.getUsername()));
        }
        return Result.error(401, "用户名或密码错误");
    }

    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest httpRequest) {
        httpRequest.getSession().invalidate();
        return Result.ok();
    }
}
