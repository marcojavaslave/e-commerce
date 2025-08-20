package com.appstrange.demoapp.userprofile.model;

import com.appstrange.demoapp.common.model.OnCreate;
import com.appstrange.demoapp.common.model.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserProfileWriteDTO {
    @NotNull(message = "Id field must be present", groups = OnUpdate.class)
    private Long id;

    @NotBlank(message = "First name field must be present", groups = OnCreate.class)
    private String firstName;

    @NotBlank(message = "Last name field must be present", groups = OnCreate.class)
    private String lastName;

    private String bio;

    private String location;

    private LocalDate birthdate;

    private String website;

    @NotNull(message = "User id field must be present", groups = OnCreate.class)
    private Long userId;
}
