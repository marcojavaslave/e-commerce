package com.appstrange.demoapp.userprofile.controller;

import com.appstrange.demoapp.auth.jwt.JwtUtils;
import com.appstrange.demoapp.auth.service.UserDetailsServiceImpl;
import com.appstrange.demoapp.common.exception.ResourceNotFoundException;
import com.appstrange.demoapp.userprofile.model.UserProfileViewDTO;
import com.appstrange.demoapp.userprofile.model.UserProfileWriteDTO;
import com.appstrange.demoapp.userprofile.service.UserProfileService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserProfileController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UserProfileControllerTest.TestConfig.class)
class UserProfileControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    @Autowired
    private ObjectMapper objectMapper;

    private UserProfileViewDTO responseUserProfileDTO;
    private UserProfileWriteDTO requestUserProfileDTO;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public UserProfileService userProfileService() {
            return Mockito.mock(UserProfileService.class);
        }

        @Bean
        JwtUtils jwtUtils() {
            return Mockito.mock(JwtUtils.class);
        }

        @Bean
        UserDetailsServiceImpl userDetailsServiceImpl() {
            return Mockito.mock(UserDetailsServiceImpl.class);
        }
    }

    @BeforeEach
    void setupSecurityContext() {
        var auth = new UsernamePasswordAuthenticationToken(
                "pippo.franco",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername("pippo.franco")
                .password("password")
                .authorities("ROLE_USER")
                .build();

        when(userDetailsServiceImpl.loadUserByUsername("pippo.franco"))
                .thenReturn(userDetails);
    }

    @BeforeEach
    void setup() {
        responseUserProfileDTO =
                UserProfileViewDTO.builder()
                    .id(1L)
                    .firstName("Pippo")
                    .lastName("Franco")
                    .bio("Biography")
                    .website("https://pippofranco.com")
                    .location("Milano")
                    .birthdate(LocalDate.of(1970, 3, 25))
                    .username("pippo.franco")
                    .email("pippof@mail.com")
                    .roles(List.of("ROLE_USER"))
                    .build();

        requestUserProfileDTO =
                UserProfileWriteDTO.builder()
                    .firstName("Pippo")
                    .lastName("Franco")
                    .bio("Biography")
                    .website("https://pippofranco.com")
                    .location("Milano")
                    .birthdate(LocalDate.of(1970, 3, 25))
                    .userId(1L)
                    .build();
    }

    @Test
    void getUserProfileById_shouldReturnUserProfileDTOAndStatus200() throws Exception {
        // Given
        when(userProfileService.getUserProfile(1L))
                .thenReturn(responseUserProfileDTO);
        //when
        mockMvc.perform(
                get("/api/user-profile/get-by-id/1")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.firstName").value("Pippo"))
                .andExpect(jsonPath("$.data.lastName").value("Franco"))
                .andExpect(jsonPath("$.data.bio").value("Biography"))
                .andExpect(jsonPath("$.data.website").value("https://pippofranco.com"))
                .andExpect(jsonPath("$.data.location").value("Milano"))
                .andExpect(jsonPath("$.data.birthdate").value("1970-03-25"))
                .andExpect(jsonPath("$.data.username").value("pippo.franco"))
                .andExpect(jsonPath("$.data.email").value("pippof@mail.com"))
                .andExpect(jsonPath("$.data.roles").value("ROLE_USER"));
    }

    @Test
    void getUserProfileById_shouldThrowExceptionWhenNotFound() throws Exception {
        // Given
        Long userProfileId = 999L;
        String exceptionSentence = "Resource UserProfile not found with id = 999.";
        when(userProfileService.getUserProfile(userProfileId))
                .thenThrow(new ResourceNotFoundException("UserProfile", "id", userProfileId));

        // when + then
        mockMvc.perform(
                get("/api/user-profile/get-by-id/" + userProfileId)
        ).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.error").value("Resource UserProfile not found with id = 999."));
    }

    @Test
    void createUserProfile_shouldCreateAndReturnResponseDTO() throws JsonProcessingException, Exception {
        // Given
        when(userProfileService.createUserProfile(requestUserProfileDTO))
                .thenReturn(responseUserProfileDTO);
        // When + Then
        mockMvc.perform(
                post("/api/user-profile/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestUserProfileDTO))
                ).andExpect(jsonPath("$.data.id").value(responseUserProfileDTO.getId()))
                .andExpect(jsonPath("$.data.firstName").value(responseUserProfileDTO.getFirstName()))
                .andExpect(jsonPath("$.data.lastName").value(responseUserProfileDTO.getLastName()))
                .andExpect(jsonPath("$.data.bio").value(responseUserProfileDTO.getBio()))
                .andExpect(jsonPath("$.data.website").value(responseUserProfileDTO.getWebsite()))
                .andExpect(jsonPath("$.data.location").value(responseUserProfileDTO.getLocation()))
                .andExpect(jsonPath("$.data.birthdate").value(responseUserProfileDTO.getBirthdate().toString()))
                .andExpect(jsonPath("$.data.username").value(responseUserProfileDTO.getUsername()))
                .andExpect(jsonPath("$.data.email").value(responseUserProfileDTO.getEmail()))
                .andExpect(jsonPath("$.data.roles").value(responseUserProfileDTO.getRoles().getFirst()))
                .andExpect(jsonPath("$.message").value("User profile created"));
    }

    @Test
    void createUserProfile_shouldReturnBadRequestWhenFirstNameIsMissing() throws Exception {
        // Given
        requestUserProfileDTO.setFirstName(null);
        // When + Then
        mockMvc.perform(
                        post("/api/user-profile/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestUserProfileDTO))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("First name field must be present"));
    }

    @Test
    void createUserProfile_shouldReturnBadRequestWhenLastNameIsBlank() throws Exception {
        // Given
        requestUserProfileDTO.setLastName("   ");
        // When + Then
        mockMvc.perform(
                        post("/api/user-profile/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestUserProfileDTO))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Last name field must be present"));
    }

    @Test
    void createUserProfile_shouldReturnBadRequestWhenUserIdIsNull() throws Exception {
        // Given
        requestUserProfileDTO.setUserId(null);
        // When + Then
        mockMvc.perform(
                        post("/api/user-profile/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestUserProfileDTO))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("User id field must be present"));
    }

    @Test
    void updateUserProfile_shouldUpdateAndReturnResponseDTO() throws Exception{
        // Given
        requestUserProfileDTO.setId(1L);
        when(userProfileService.updateUserProfile(requestUserProfileDTO))
                .thenReturn(responseUserProfileDTO);
        // When + Then
        mockMvc.perform(
                put("/api/user-profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestUserProfileDTO))
            ).andExpect(jsonPath("$.data.id").value(responseUserProfileDTO.getId()))
            .andExpect(jsonPath("$.data.firstName").value(responseUserProfileDTO.getFirstName()))
            .andExpect(jsonPath("$.data.lastName").value(responseUserProfileDTO.getLastName()))
            .andExpect(jsonPath("$.data.bio").value(responseUserProfileDTO.getBio()))
            .andExpect(jsonPath("$.data.website").value(responseUserProfileDTO.getWebsite()))
            .andExpect(jsonPath("$.data.location").value(responseUserProfileDTO.getLocation()))
            .andExpect(jsonPath("$.data.birthdate").value(responseUserProfileDTO.getBirthdate().toString()))
            .andExpect(jsonPath("$.data.username").value(responseUserProfileDTO.getUsername()))
            .andExpect(jsonPath("$.data.email").value(responseUserProfileDTO.getEmail()))
            .andExpect(jsonPath("$.data.roles").value(responseUserProfileDTO.getRoles().getFirst()))
            .andExpect(jsonPath("$.message").value("User profile updated."));
    }

    @Test
    void updateUserProfile_shouldReturnBadRequestIfUserProfileIdIsMissing() throws Exception {
        // Given
        requestUserProfileDTO.setId(null);
        String errorMsg = "Id field must be present";
        // When + Then
        mockMvc.perform(
                put("/api/user-profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestUserProfileDTO))
                )
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.error").value(errorMsg))
                .andExpect(status().isBadRequest());
    }
}