
package com.ecommerce.auth.service;

import com.ecommerce.auth.dto.RegisterRequest;
import com.ecommerce.auth.dto.RegisterResponse;
import com.ecommerce.auth.dto.LoginRequest;
import com.ecommerce.auth.dto.LoginResponse;

import com.ecommerce.auth.entity.UserCredential;
import com.ecommerce.auth.enums.Role;
import com.ecommerce.auth.exception.DuplicateEmailException;
import com.ecommerce.auth.repository.UserCredentialRepository;
import com.ecommerce.auth.security.CustomUserDetails;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserCredentialRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // Constructor Injection

    public AuthService(
            UserCredentialRepository repository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Login API Business Logic

    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        Authentication authentication =
                authenticationManager.authenticate(

                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        email,
                                        request.password()
                                )
                );

        CustomUserDetails user =
                (CustomUserDetails) authentication.getPrincipal();

        String role = user.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        // Generate JWT after successful authentication

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                user.getId(),
                user.getUsername(),
                role,
                token,
                "Bearer",
                jwtService.getExpiration(),
                "Login successful"
        );
    }

    // Registration API Business Logic

    public RegisterResponse register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(email)) {

            throw new DuplicateEmailException(
                    "Email is already registered"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes"
            );
        }

        UserCredential user = new UserCredential();

        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        user.setRole(Role.USER);

        user.setEnabled(true);

        UserCredential savedUser;

        try {

            savedUser = repository.saveAndFlush(user);

        } catch (DataIntegrityViolationException ex) {

            if (repository.existsByEmail(email)) {

                throw new DuplicateEmailException(
                        "Email is already registered"
                );
            }

            throw ex;
        }

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "User registered successfully"
        );
    }
}
