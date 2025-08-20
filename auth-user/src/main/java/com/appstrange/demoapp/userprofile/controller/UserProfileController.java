package com.appstrange.demoapp.userprofile.controller;

import com.appstrange.demoapp.common.model.OnCreate;
import com.appstrange.demoapp.common.model.OnUpdate;
import com.appstrange.demoapp.common.response.RestData;
import com.appstrange.demoapp.common.response.RestResponse;
import com.appstrange.demoapp.userprofile.model.UserProfileViewDTO;
import com.appstrange.demoapp.userprofile.model.UserProfileWriteDTO;
import com.appstrange.demoapp.userprofile.service.UserProfileService;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-profile")
public class UserProfileController {
    private final UserProfileService userProfileService;

    public UserProfileController(
            UserProfileService userProfileService
    ) {
        this.userProfileService = userProfileService;
    }

    @PostMapping("/create")
    public ResponseEntity<RestData> createUserProfile(
            @RequestBody @Validated(OnCreate.class) UserProfileWriteDTO userProfileWriteDTO
    ) {
        UserProfileViewDTO userProfileViewDTO = userProfileService.createUserProfile(userProfileWriteDTO);
        RestData data = RestResponse.success(userProfileViewDTO, "User profile created");
        return new ResponseEntity<>(data, HttpStatus.CREATED);
    }

    @GetMapping("/get-by-id/{userProfileId}")
    public ResponseEntity<RestData> getUserProfileById(
            @PathVariable @Min(1) Long userProfileId
    ) {
        UserProfileViewDTO userProfileViewDTO = userProfileService.getUserProfile(userProfileId);
        RestData data = RestResponse.success(userProfileViewDTO, "User profile found.");
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<RestData> updateUserProfile(
            @RequestBody @Validated(OnUpdate.class) UserProfileWriteDTO userProfileWriteDTO
    ) {
        UserProfileViewDTO userProfileViewDTO = userProfileService.updateUserProfile(userProfileWriteDTO);
        RestData data = RestResponse.success(userProfileViewDTO, "User profile updated.");
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    // DELETE SOLO AUTH USER
    /*@DeleteMapping("/delete/{userProfileId}")
    public ResponseEntity<RestData> deleteUserProfile(
            @PathVariable @Min(1) Long userProfileId
    ) {
        Long userProfileDeletedId = userProfileService.deleteUserProfile(userProfileId);
        RestData data = RestResponse.success(userProfileDeletedId, "User profile deleted.");
        return new ResponseEntity<>(data, HttpStatus.OK);
    }*/
}
