package com.appstrange.demoapp.common.util;

import com.appstrange.demoapp.common.model.OwnedByUserProfile;
import com.appstrange.demoapp.common.model.UserProfileViewRoleDTO;
import com.appstrange.demoapp.common.model.UserRole;
import com.appstrange.demoapp.common.service.CommonService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthUtils {
    private final CommonService commonService;

    public AuthUtils(CommonService commonService) {
        this.commonService = commonService;
    }

    public void verifyUserAuthorizationOnResource(OwnedByUserProfile resource, String operationType) {
        UserProfileViewRoleDTO userProfileViewRoleDTO = commonService.getUserProfileRoles(resource.getUserProfileId());
        List<String> roles = userProfileViewRoleDTO.getRoles();
        boolean isOwner = userProfileViewRoleDTO.getId().equals(resource.getUserProfileId());
        boolean isAdmin = roles.contains(UserRole.ROLE_ADMIN.name());
        ExceptionUtils.permittedOrThrow(
                (isOwner || isAdmin),
                operationType,
                resource.getClass().toString().substring(7)
        );
    }
}
