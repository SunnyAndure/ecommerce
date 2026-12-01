package com.ecommerce.auth.security;

import com.ecommerce.auth.entity.UserCredential;
import com.ecommerce.auth.repository.UserCredentialRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserCredentialRepository repository;

    public CustomUserDetailsService(
            UserCredentialRepository repository) {

        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        String email = username.trim()
                .toLowerCase(Locale.ROOT);

        UserCredential user = repository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        return new CustomUserDetails(user);
    }
}