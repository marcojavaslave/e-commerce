package com.appstrange.demoapp.userprofile.controller;

import com.appstrange.demoapp.common.model.UserProfileViewCommentDTO;
import com.appstrange.demoapp.common.model.UserProfileViewPostDTO;
import com.appstrange.demoapp.common.model.UserProfileViewRoleDTO;
import com.appstrange.demoapp.userprofile.service.UserProfileService;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/user-profile")
public class InternalUserProfileController {
    private final UserProfileService userProfileService;

    public InternalUserProfileController(
            UserProfileService userProfileService
    ) {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/get-user-profile-for-post/{userProfileId}")
    public UserProfileViewPostDTO getUserProfileDTOForPost(
            @PathVariable Long userProfileId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader
    ) {
        System.out.println(">>>>>> RECEIVED TOKEN: " + authorizationHeader);
        return userProfileService.getUserProfileForPost(userProfileId);
        //UserProfileViewPostDTO userProfileViewPostDTO =
        //        userProfileService.getUserProfileForPost(userProfileId);
        // RestData data = RestResponse.success(userProfileViewPostDTO, "User profile found.");
        // return new ResponseEntity<>(data, HttpStatus.OK);
    }

    @GetMapping("/get-user-profile-from-username/{username}")
    public UserProfileViewPostDTO getUserProfileFromUsername(
            @PathVariable String username
    ) {
        return userProfileService.getUserProfileFromUsername(username);
    }

    @GetMapping("/get-user-profile-for-comment/{userProfileId}")
    UserProfileViewCommentDTO getUserProfileDTOForComment(
            @PathVariable Long userProfileId
    ) {
        return userProfileService.getUserProfileDTOForComment(userProfileId);
    }

    @GetMapping("/get-user-profile-for-roles/{userProfileId}")
    UserProfileViewRoleDTO getUserProfileForRoles(
            @PathVariable @Min(1) Long userProfileId
    ) {
        return userProfileService.getUserProfileDTOForRoles(userProfileId);
    }
}
