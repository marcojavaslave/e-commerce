package com.appstrange.demoapp.userprofile.database.entity;

import com.appstrange.demoapp.auth.database.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

//CREATE TABLE profile.user_profile (
//        id bigserial NOT NULL,
//        user_id int8 NOT NULL,
//        first_name varchar NOT NULL,
//        last_name varchar NOT NULL,
//        bio text NULL,
//        avatar_url varchar NULL,
//	      "location" varchar NULL,
//        birthdate date NULL,
//        website varchar NULL,
//        CONSTRAINT user_profile_pkey PRIMARY KEY (id),
//CONSTRAINT user_profile_user_id_fkey FOREIGN KEY (user_id) REFERENCES auth.users(id)
//);
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "user_profile", schema = "profile")
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "bio")
    private String bio;

    @Column(name = "location")
    private String location;

    @Column(name = "birthdate")
    private LocalDate birthdate;

    @Column(name = "website")
    private String website;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
