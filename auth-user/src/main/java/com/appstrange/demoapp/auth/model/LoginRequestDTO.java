package com.appstrange.demoapp.auth.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequestDTO {
    @NotBlank(message = "Username field must be present")
    private String username;
    @NotBlank(message = "Password field must be present")
    private String password;
}
