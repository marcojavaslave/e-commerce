package com.appstrange.demoapp.auth.model;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserUpdateRequestDTO implements UserDTO {

    private String username;

    @Email(message = "Invalid email format")
    private String email;

    private String password;

    private Set<String> roles;
}
