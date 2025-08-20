package com.appstrange.demoapp.auth.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignupRequestDTO implements UserDTO {
    @NotBlank(message = "Username field must be present")
    private String username;

    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password field must be present")
    private String password;

    private Set<String> roles;
}
