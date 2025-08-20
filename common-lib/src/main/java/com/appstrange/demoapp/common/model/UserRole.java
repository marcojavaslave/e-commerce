package com.appstrange.demoapp.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
    ROLE_USER,
    ROLE_ADMIN,
    ROLE_MODERATOR;
}
