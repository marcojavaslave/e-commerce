package com.appstrange.demoapp.auth.controller;

import com.appstrange.demoapp.auth.model.*;
import com.appstrange.demoapp.auth.service.AuthService;
import com.appstrange.demoapp.common.response.RestData;
import com.appstrange.demoapp.common.response.RestResponse;
import com.appstrange.demoapp.userprofile.model.UserProfileViewDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
@Valid
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<RestData> login(
            @RequestBody @Valid LoginRequestDTO loginRequestDTO
    ) {
        JwtResponseDTO jwtResponseDTO = authService.authenticate(loginRequestDTO);
        RestData data = RestResponse.success(jwtResponseDTO, "Login success.");
        return ResponseEntity.ok(data);
    }

    @PostMapping("/register")
    public ResponseEntity<RestData> register(
            @RequestBody @Valid RegistrationDTO registrationDTO
    ) {
        UserProfileViewDTO userProfileViewDTO = authService.register(registrationDTO);
        RestData data = RestResponse.success(userProfileViewDTO, "Signup success.");
        return ResponseEntity.ok(data);
    }

    @PutMapping("/update")
    public ResponseEntity<RestData> update(
            @RequestBody @Valid UserUpdateRequestDTO userUpdateRequestDTO
    ) {
        Long userId = authService.update(userUpdateRequestDTO);
        RestData data = RestResponse.success(userId, "Update success.");
        return ResponseEntity.ok(data);
    }

    @PutMapping("/change-password")
    public ResponseEntity<RestData> changePassword(
            @RequestBody @Valid ChangePasswordDTO changePasswordDTO
    ) {
        authService.changePassword(changePasswordDTO);
        RestData data = RestResponse.success(null, "Password changed.");
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    @DeleteMapping("/delete/{authId}")
    public ResponseEntity<RestData> delete(
            @PathVariable @Min(1) Long authId
    ) {
        Long deletedAuthId = authService.delete(authId);
        RestData data = RestResponse.success(deletedAuthId, "Auth user deleted.");
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    @DeleteMapping("/delete-me")
    public ResponseEntity<RestData> deleteMe() {
        Long deletedAuthId = authService.deleteMe();
        RestData data = RestResponse.success(deletedAuthId, "Auth user deleted.");
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

//    POST /refresh-token	Rinnovo token
//    GET /me	Info utente corrente
}
