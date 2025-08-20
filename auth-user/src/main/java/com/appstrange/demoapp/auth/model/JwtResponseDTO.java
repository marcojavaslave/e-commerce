package com.appstrange.demoapp.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JwtResponseDTO {
    private Long id;
    private String token;
    private String type;
    private String username;
    private String email;
    private List<String> roles;
}
