package com.appstrange.demoapp.common.service;

import com.appstrange.demoapp.common.client.UserProfileCommonClient;
import com.appstrange.demoapp.common.model.UserProfileViewRoleDTO;
import org.springframework.stereotype.Service;

@Service
public class CommonService {
    private final UserProfileCommonClient userProfileCommonClient;

    public CommonService(UserProfileCommonClient userProfileCommonClient) {
        this.userProfileCommonClient = userProfileCommonClient;
    }

    public UserProfileViewRoleDTO getUserProfileRoles(Long userProfileId) {
        return userProfileCommonClient.getUserProfileForRoles(userProfileId);
    }
}
