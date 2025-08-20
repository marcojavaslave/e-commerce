package com.demoapps.ecommerce.model;

import com.appstrange.demoapp.common.model.OnCreate;
import com.appstrange.demoapp.common.model.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryWriteDTO {
    @NotNull(message = "Id field must be present", groups = OnUpdate.class)
    private Long id;

    @NotBlank(message = "Name field must be present", groups = OnCreate.class)
    private String name;

    private String description;
}
