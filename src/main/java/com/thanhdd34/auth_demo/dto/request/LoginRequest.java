package com.thanhdd34.auth_demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @NotBlank(message = "Vui lòng nhập tài khoản hoặc email!")
    private String identifier;
    @NotBlank(message = "Vui lòng nhập mật khẩu!")
    private String password;
}
