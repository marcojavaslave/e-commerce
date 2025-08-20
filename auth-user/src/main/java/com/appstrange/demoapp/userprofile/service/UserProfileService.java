package com.appstrange.demoapp.userprofile.service;

import com.appstrange.demoapp.auth.database.entity.Role;
import com.appstrange.demoapp.auth.database.entity.User;
import com.appstrange.demoapp.auth.database.repository.UserRepository;
import com.appstrange.demoapp.common.model.UserProfileViewCommentDTO;
import com.appstrange.demoapp.common.model.UserProfileViewPostDTO;
import com.appstrange.demoapp.common.model.UserProfileViewRoleDTO;
import com.appstrange.demoapp.common.util.RepositoryUtils;
import com.appstrange.demoapp.common.util.UpdateUtils;
import com.appstrange.demoapp.userprofile.database.entity.UserProfile;
import com.appstrange.demoapp.userprofile.database.repository.UserProfileRepository;
import com.appstrange.demoapp.userprofile.model.UserProfileViewDTO;
import com.appstrange.demoapp.userprofile.model.UserProfileWriteDTO;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class UserProfileService {
    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;

    public UserProfileService(
            UserProfileRepository userProfileRepository,
            UserRepository userRepository
    ) {
        this.userProfileRepository = userProfileRepository;
        this.userRepository = userRepository;
    }

    public UserProfileViewDTO createUserProfileAfterRegister(
            @Valid UserProfileWriteDTO userProfileWriteDTO,
            User user
    ) {
        UserProfile userProfile = userProfileRepository.save(
                mapUserProfile(
                        userProfileWriteDTO,
                        user
                )
        );
        return mapToDTO(userProfile);
    }

    public UserProfile mapUserProfile(
            UserProfileWriteDTO userProfileWriteDTO,
            User user
    ) {
        UserProfile userProfile = new UserProfile();
        userProfile.setFirstName(userProfileWriteDTO.getFirstName());
        userProfile.setLastName(userProfileWriteDTO.getLastName());
        userProfile.setBio(Optional.ofNullable(userProfileWriteDTO.getBio()).orElse(""));
        userProfile.setLocation(Optional.ofNullable(userProfileWriteDTO.getLocation()).orElse(""));
        userProfile.setBirthdate(userProfileWriteDTO.getBirthdate());
        userProfile.setWebsite(Optional.ofNullable(userProfileWriteDTO.getWebsite()).orElse(""));
        userProfile.setUser(user);
        return userProfile;
    }

    public UserProfileViewDTO createUserProfile(@Valid UserProfileWriteDTO userProfileWriteDTO) {
        User user = RepositoryUtils.getOrThrow(
                userRepository.findById(userProfileWriteDTO.getUserId()),
                "User",
                "id",
                userProfileWriteDTO.getUserId()
        );
        UserProfile userProfile = userProfileRepository.save(
                mapUserProfile(
                        userProfileWriteDTO,
                        user
                )
        );
        return mapToDTO(userProfile);
    }

    public UserProfileViewDTO mapToDTO(UserProfile userProfile) {
        return UserProfileViewDTO.builder()
                .id(userProfile.getId())
                .firstName(userProfile.getFirstName())
                .lastName(userProfile.getLastName())
                .bio(userProfile.getBio())
                .location(userProfile.getLocation())
                .birthdate(userProfile.getBirthdate())
                .website(userProfile.getWebsite())
                .email(userProfile.getUser().getEmail())
                .username(userProfile.getUser().getUsername())
                .roles(
                        userProfile.getUser().getRoles().stream()
                                .map(Role::getName)
                                .toList()
                ).build();
    }

    public UserProfileViewDTO getUserProfile(Long userProfileId) {
        UserProfile userProfile = RepositoryUtils.getOrThrow(
                userProfileRepository.findById(userProfileId),
                "UserProfile",
                "id",
                userProfileId
        );
        return mapToDTO(userProfile);
    }

    public UserProfileViewPostDTO getUserProfileForPost(Long userProfileId) {
        UserProfile userProfile = RepositoryUtils.getOrThrow(
                userProfileRepository.findById(userProfileId),
                "UserProfile",
                "id",
                userProfileId
        );
        return mapToDTOForPost(userProfile);
    }

    public UserProfileViewPostDTO mapToDTOForPost(UserProfile userProfile) {
        return UserProfileViewPostDTO.builder()
                .id(userProfile.getId())
                .firstName(userProfile.getFirstName())
                .lastName(userProfile.getLastName())
                .username(userProfile.getUser().getUsername())
                .build();
    }

    public UserProfileViewDTO updateUserProfile(UserProfileWriteDTO userProfileWriteDTO) {
        UserProfile userProfile = RepositoryUtils.getOrThrow(
                userProfileRepository.findById(userProfileWriteDTO.getId()),
                "UserProfile",
                "id",
                userProfileWriteDTO.getId()
        );
        UpdateUtils.updateIfNotNull(userProfile::setFirstName, userProfileWriteDTO.getFirstName());
        UpdateUtils.updateIfNotNull(userProfile::setLastName, userProfileWriteDTO.getLastName());
        UpdateUtils.updateIfNotNull(userProfile::setBio, userProfileWriteDTO.getBio());
        UpdateUtils.updateIfNotNull(userProfile::setLocation, userProfileWriteDTO.getLocation());
        UpdateUtils.updateIfNotNull(userProfile::setBirthdate, userProfileWriteDTO.getBirthdate());
        UpdateUtils.updateIfNotNull(userProfile::setWebsite, userProfileWriteDTO.getWebsite());
        return mapToDTO(userProfileRepository.save(userProfile));
    }

    // DELETE SOLO SU AUTH USER
    /*public Long deleteUserProfile(Long userProfileId) {
        RepositoryUtils.existsOrThrow(
                userProfileRepository.existsById(userProfileId),
                "UserProfile",
                "Id",
                userProfileId
        );
        userProfileRepository.deleteById(userProfileId);
        return userProfileId;
    }*/

    public UserProfileViewPostDTO getUserProfileFromUsername(String username) {
        UserProfile userProfile = RepositoryUtils.getOrThrow(
                userProfileRepository.findByUsername(username),
                "UserProfile",
                "username",
                username
        );
        return mapToDTOForPost(userProfile);
    }

    public UserProfileViewCommentDTO getUserProfileDTOForComment(Long userProfileId) {
        return RepositoryUtils.getOrThrow(
                userProfileRepository.findByIdForComment(userProfileId),
                "UserProfile",
                "id",
                userProfileId
        );
    }

    public UserProfileViewRoleDTO getUserProfileDTOForRoles(Long userProfileId) {
        UserProfile userProfile = RepositoryUtils.getOrThrow(
                userProfileRepository.findById(userProfileId),
                "UserProfile",
                "id",
                userProfileId
        );
        return UserProfileViewRoleDTO.builder()
                .id(userProfile.getId())
                .username(userProfile.getUser().getUsername())
                .roles(
                        userProfile.getUser().getRoles().stream()
                                .map(Role::getName)
                                .toList()
                ).build();
    }
}
