package com.appstrange.demoapp.userprofile.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserProfileViewDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String bio;
    private String location;
    private LocalDate birthdate;
    private String website;
    private String username;
    private String email;
    private List<String> roles;
}
