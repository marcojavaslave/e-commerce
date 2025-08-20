package com.appstrange.demoapp.auth.model;

import java.util.Set;

public interface UserDTO {
    public String getUsername();

    public String getEmail();

    public String getPassword();

    public Set<String> getRoles();
}
