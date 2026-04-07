package com.thanhdd34.auth_demo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "Tên đăng nhập không được để trống!")
    @Size(min = 5, max = 20, message = "Tên đăng nhập phải từ 5 đến 20 kí tự!")
    private String username;
    @NotBlank(message = "Email không được để trống!")
    @Email(message = "Email không đúng định dạng!")
    private String email;
    @NotBlank(message = "Mật khẩu không được để trống!")
    @Size(min = 6, max = 15, message = "Mật khẩu có độ dài từ 5 đến 15 kí tự")
    private String password;
}
