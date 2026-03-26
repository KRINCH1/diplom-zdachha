package com.itbook.service;

import com.itbook.dto.AuthResponse;
import com.itbook.dto.LoginRequest;
import com.itbook.dto.RegisterRequest;
import com.itbook.model.User;
import com.itbook.model.UserRole;
import com.itbook.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class AuthService {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for {}", request.getEmail());
        User user = userService.getUserByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный пароль");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("Аккаунт деактивирован");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        log.info("Login success for userId={}", user.getId());
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Register attempt for {}", request.getEmail());
        if (userService.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName() != null ? request.getFullName() : request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(UserRole.STUDENT);
        user = userService.saveUser(user);
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        log.info("Register success for userId={}", user.getId());
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }
}
