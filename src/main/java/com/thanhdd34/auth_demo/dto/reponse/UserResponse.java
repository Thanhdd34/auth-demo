package com.thanhdd34.auth_demo.dto.reponse;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.thanhdd34.auth_demo.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private Role role;

    @JsonProperty("created_at")
    private String createdAt;
}
