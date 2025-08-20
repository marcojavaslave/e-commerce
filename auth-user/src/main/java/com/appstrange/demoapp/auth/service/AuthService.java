package com.appstrange.demoapp.auth.service;

import com.appstrange.demoapp.auth.database.entity.Role;
import com.appstrange.demoapp.auth.database.entity.User;
import com.appstrange.demoapp.auth.database.repository.RoleRepository;
import com.appstrange.demoapp.auth.database.repository.UserRepository;
import com.appstrange.demoapp.auth.jwt.JwtUtils;
import com.appstrange.demoapp.auth.model.*;
import com.appstrange.demoapp.common.util.RepositoryUtils;
import com.appstrange.demoapp.common.util.UpdateUtils;
import com.appstrange.demoapp.userprofile.model.UserProfileViewDTO;
import com.appstrange.demoapp.userprofile.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Validated
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserProfileService userProfileService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtUtils jwtUtils,
            UserProfileService userProfileService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.userProfileService = userProfileService;
    }

    public JwtResponseDTO authenticate(@Valid LoginRequestDTO loginRequestDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDTO.getUsername(),
                        loginRequestDTO.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        SecurityUser userDetails = (SecurityUser) authentication.getPrincipal();
        String jwt = jwtUtils.generateToken(userDetails.getUsername());
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return mapToDTO(userDetails, jwt, roles);
    }

    public UserProfileViewDTO register(RegistrationDTO registrationDTO) {
        RepositoryUtils.notExistsOrThrow(
                userRepository.existsByUsername(registrationDTO.getSignup().getUsername()),
                "User",
                "username",
                registrationDTO.getSignup().getUsername()
        );
        RepositoryUtils.notExistsOrThrow(
                userRepository.existsByEmail(registrationDTO.getSignup().getEmail()),
                "User",
                "email",
                registrationDTO.getSignup().getEmail()
        );
        User user = userRepository.save(
                buildUser(registrationDTO.getSignup())
        );
        return userProfileService.createUserProfileAfterRegister(
                registrationDTO.getUserProfile(),
                user
        );
    }

    public User buildUser(
            SignupRequestDTO signupRequestDTO
    ) {
        return User.builder()
                .username(signupRequestDTO.getUsername())
                .email(Optional.ofNullable(signupRequestDTO.getEmail()).orElse(""))
                .password(passwordEncoder.encode(signupRequestDTO.getPassword()))
                .roles(setRoles(signupRequestDTO))
                .enabled(true)
                .created_at(LocalDateTime.now())
                .build();
    }

    public Long update(
            UserUpdateRequestDTO userUpdateRequestDTO
    ) {
        User user = getAuthenticatedUser();
        UpdateUtils.updateIfNotNull(user::setUsername, userUpdateRequestDTO.getUsername());
        UpdateUtils.updateIfNotNull(user::setEmail, userUpdateRequestDTO.getEmail());
        UpdateUtils.updateIfNotNull(user::setRoles, setRoles(userUpdateRequestDTO));
        return userRepository.save(user).getId();
    }

    public void changePassword(
            @Valid ChangePasswordDTO changePasswordDTO
    ) {
        User user = getAuthenticatedUser();
        if(!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword()))
            throw new IllegalArgumentException("Error: old password is incorrect.");
        isAValidPassword(changePasswordDTO.getNewPassword());
        user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
        userRepository.save(user);
    }

    public void isAValidPassword(String password) {
        if(password.length() < 5)
            throw new IllegalArgumentException("Password is too short (min 5)");
    }

    public String getAuthenticatedUsername() {
        Optional<Authentication> authentication =
                Optional.of(SecurityContextHolder.getContext().getAuthentication());
        return authentication.orElseThrow(
                () -> new IllegalStateException("No authenticated user found.")
            ).getName();
    }

    public User getAuthenticatedUser() {
        String username = getAuthenticatedUsername();
        return RepositoryUtils.getOrThrow(
                userRepository.findByUsername(username),
                "User",
                "username",
                username
                );
    }

    public JwtResponseDTO mapToDTO(
            SecurityUser userDetails,
            String jwt,
            List<String> roles
    ) {
        return JwtResponseDTO.builder()
                .id(userDetails.getUser().getId())
                .token(jwt)
                .type("Bearer")
                .username(userDetails.getUsername())
                .email(userDetails.getUser().getEmail())
                .roles(roles)
                .build();
    }

    public Set<Role> setRoles(UserDTO userDTO) {
        Set<String> rolesStr = userDTO.getRoles();
        Set<Role> roles = new HashSet<>();
        if(rolesStr == null || rolesStr.isEmpty()) {
            Role userRole = RepositoryUtils.getOrThrow(
                    roleRepository.findByName("USER"),
                    "Role",
                    "roleName",
                    "USER"
            );
            roles.add(userRole);
        } else {
            for(String role: rolesStr) {
                if("admin".equalsIgnoreCase(role))
                    roles.add(
                            RepositoryUtils.getOrThrow(
                                roleRepository.findByName("ADMIN"),
                                "Role",
                                "roleName",
                                "ADMIN"
                            )
                    );
                else
                    roles.add(
                            RepositoryUtils.getOrThrow(
                                roleRepository.findByName("USER"),
                                "Role",
                                "roleName",
                                "USER"
                            )
                    );
            }
        }
        return roles;
    }
    // Soft delete (consigliato)
    // Contrassegni l’utente come disabilitato (enabled = false) senza rimuoverlo dal DB.
    public Long delete(Long authId) {
        User user = RepositoryUtils.getOrThrow(
                userRepository.findById(authId),
                "User",
                "Id",
                authId
                );
        user.setEnabled(false);
        return userRepository.save(user).getId();
    }

    public Long deleteMe() {
        User user = getAuthenticatedUser();
        user.setEnabled(false);
        return userRepository.save(user).getId();
    }
}
