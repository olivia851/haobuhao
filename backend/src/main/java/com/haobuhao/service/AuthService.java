package com.haobuhao.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthService {

    @Value("${app.auth.username}")
    private String configUsername;

    @Value("${app.auth.password}")
    private String configPassword;

    public boolean authenticate(String username, String password) {
        log.info("用户登录尝试: {}", username);
        return configUsername.equals(username) && configPassword.equals(password);
    }
}
