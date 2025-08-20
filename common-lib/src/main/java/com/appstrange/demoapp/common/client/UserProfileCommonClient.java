package com.appstrange.demoapp.common.client;

import com.appstrange.demoapp.common.model.UserProfileViewRoleDTO;
import jakarta.validation.constraints.Min;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "user-profile-common-client",
        url = "${user.service.url}",
        configuration = com.appstrange.demoapp.common.config.FeignInterceptorConfig.class
)
public interface UserProfileCommonClient {

    @GetMapping("/internal/user-profile/get-user-profile-for-roles/{userProfileId}")
    UserProfileViewRoleDTO getUserProfileForRoles(
            @PathVariable @Min(1) Long userProfileId
    );
}
