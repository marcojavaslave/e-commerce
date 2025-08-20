package com.appstrange.demoapp.auth.service;

import com.appstrange.demoapp.auth.database.entity.User;
import com.appstrange.demoapp.auth.database.repository.UserRepository;
import com.appstrange.demoapp.common.util.RepositoryUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    public UserDetailsServiceImpl(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String username
    ) throws UsernameNotFoundException {
        User user = RepositoryUtils.getOrThrow(
                userRepository.findByUsername(username),
                "User",
                "username",
                username
        );
        RepositoryUtils.enabledOrThrow(
                user.getEnabled(),
                "username",
                username
        );
        return new SecurityUser(user);
    }
}
