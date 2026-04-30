package com.thanhdd34.auth_demo.controller;

import com.thanhdd34.auth_demo.dto.reponse.AuthReponse;
import com.thanhdd34.auth_demo.dto.reponse.UserResponse;
import com.thanhdd34.auth_demo.dto.request.LoginRequest;
import com.thanhdd34.auth_demo.dto.request.RegisterRequest;
import com.thanhdd34.auth_demo.entity.User;
import com.thanhdd34.auth_demo.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody
                                                 RegisterRequest registerRequest){
        UserResponse userResponse = authService.register(registerRequest);

        return ResponseEntity.ok(userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthReponse> login(@Valid @RequestBody
                                                  LoginRequest loginRequest){
        AuthReponse authReponse = authService.login(loginRequest);
        return ResponseEntity.ok(authReponse);
    }
    @PostMapping("/refresh")
    public ResponseEntity<AuthReponse> refresh (@RequestBody Map<String, String> body){
        String refreshToken = body.get("refresh_token");
        if (refreshToken == null || refreshToken.isBlank()){
            throw  new RuntimeException("Refresh token không được để trống!");
        }
        AuthReponse authReponse = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(authReponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refresh_token");

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new RuntimeException("Refresh token không được để trống!");
        }

        authService.logout(refreshToken);

        return ResponseEntity.ok(Map.of("message", "Đăng xuất thành công!"));
    }


}
