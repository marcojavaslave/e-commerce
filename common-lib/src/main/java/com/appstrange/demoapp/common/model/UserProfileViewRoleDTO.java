package com.appstrange.demoapp.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserProfileViewRoleDTO {
    private Long id;
    private String username;
    private List<String> roles;
}
