package com.networkinventory.apigateway.controller;

import com.networkinventory.apigateway.dto.request.UserCreateRequest;
import com.networkinventory.apigateway.dto.response.UserResponse;
import com.networkinventory.apigateway.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // GET ALL USERS

    @GetMapping
    public List<UserResponse> getAllUsers() {

        return userService.getAllUsers();
    }

    // GET USER BY USERNAME

    @GetMapping("/{username}")
    public UserResponse getUserByUsername(
            @PathVariable String username
    ) {
        return userService.getUserByUsername(username);
    }

    // CREATE USER

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserCreateRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }

    // DELETE USER

    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String username,
            Authentication authentication
    ) {
        userService.deleteUser(
                username,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}