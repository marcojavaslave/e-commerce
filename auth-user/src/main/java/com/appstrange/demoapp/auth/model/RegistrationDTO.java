package com.appstrange.demoapp.auth.model;

import com.appstrange.demoapp.userprofile.model.UserProfileWriteDTO;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationDTO {
    @Valid
    SignupRequestDTO signup;

    @Valid
    UserProfileWriteDTO userProfile;
}
