package com.appstrange.demoapp.userprofile.database.repository;

import com.appstrange.demoapp.common.model.UserProfileViewCommentDTO;
import com.appstrange.demoapp.common.model.UserProfileViewRoleDTO;
import com.appstrange.demoapp.userprofile.database.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    @Query("select up from UserProfile up where up.user.username = :username")
    Optional<UserProfile> findByUsername(String username);

    @Query("select com.appstrange.demoapp.common.model.UserProfileViewCommentDTO(" +
        "up.id, up.user.username) from UserProfile up where up.id = :userProfileId")
    Optional<UserProfileViewCommentDTO> findByIdForComment(Long userProfileId);

    @Query("select com.appstrange.demoapp.common.model.UserProfileViewCommentDTO(" +
            "up.id, up.user.username, null) from UserProfile up where up.id = :userProfileId")
    Optional<UserProfileViewRoleDTO> findByIdDTOForRoles(Long userProfileId);
}
