package com.networkinventory.apigateway.service;

import com.networkinventory.apigateway.dto.request.UserCreateRequest;
import com.networkinventory.apigateway.dto.response.UserResponse;
import com.networkinventory.apigateway.exception.ConflictException;
import com.networkinventory.apigateway.exception.ResourceNotFoundException;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final JdbcUserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public UserService(
            JdbcUserDetailsManager userDetailsManager,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate
    ) {
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    // GET ALL USERS

    public List<UserResponse> getAllUsers() {

        List<String> usernames = jdbcTemplate.queryForList(
                "SELECT username FROM dbo.api_users ORDER BY username",
                String.class
        );

        return usernames.stream()
                .map(this::findUser)
                .map(this::toResponse)
                .toList();
    }

    // GET USER BY USERNAME

    public UserResponse getUserByUsername(String username) {

        return toResponse(findUser(username));
    }

    // CREATE USER

    @Transactional
    public UserResponse createUser(UserCreateRequest request) {

        if (userDetailsManager.userExists(request.getUsername())) {
            throw new ConflictException(
                    "Username already exists"
            );
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password cannot exceed 72 UTF-8 bytes"
            );
        }

        UserDetails user = User.builder()
                .username(request.getUsername())
                .password(
                        passwordEncoder.encode(request.getPassword())
                )
                .roles(request.getRole())
                .disabled(false)
                .build();

        try {
            userDetailsManager.createUser(user);
        } catch (DuplicateKeyException e) {
            throw new ConflictException(
                    "Username already exists"
            );
        }

        return toResponse(user);
    }

    // DELETE USER

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void deleteUser(
            String username,
            String authenticatedUsername
    ) {
        UserDetails user = findUser(username);

        // Prevent administrators from deleting themselves

        if (user.getUsername().equalsIgnoreCase(
                authenticatedUsername
        )) {
            throw new ConflictException(
                    "You cannot delete your own account"
            );
        }

        // Check whether the target user is an enabled ADMIN

        boolean isAdmin = user.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        if (isAdmin && user.isEnabled()) {

            Integer adminCount = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(DISTINCT u.username)
                    FROM dbo.api_users u
                    JOIN dbo.api_authorities a
                        ON u.username = a.username
                    WHERE a.authority = 'ROLE_ADMIN'
                        AND u.enabled = 1
                    """,
                    Integer.class
            );

            if (adminCount == null || adminCount <= 1) {
                throw new ConflictException(
                        "Cannot delete the last enabled administrator"
                );
            }
        }

        userDetailsManager.deleteUser(user.getUsername());
    }

    // HELPER: FIND USER

    private UserDetails findUser(String username) {

        try {
            return userDetailsManager.loadUserByUsername(username);

        } catch (UsernameNotFoundException e) {

            throw new ResourceNotFoundException(
                    "User not found: " + username
            );
        }
    }

    // HELPER: MAP USER TO RESPONSE

    private UserResponse toResponse(UserDetails user) {

        List<String> roles = user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new UserResponse(
                user.getUsername(),
                user.isEnabled(),
                roles
        );
    }
}