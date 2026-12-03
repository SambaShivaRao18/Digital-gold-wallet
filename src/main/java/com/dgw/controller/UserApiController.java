package com.dgw.controller;

import com.dgw.dto.request.UserRequest;
import com.dgw.dto.response.UserResponse;

import com.dgw.service.UserService;
import com.dgw.util.PaginationUtil;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserService userService;

    public UserApiController(UserService userService) {

        this.userService = userService;
    }

    // Get all users
    @GetMapping
    public Page<UserResponse> getUsers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable =
                PaginationUtil.createPageable(
                        page,
                        size,
                        "userId"
                );

        return userService.searchUsers(
                keyword,
                pageable
        );
    }

    // Get user by ID
    @GetMapping("/{id}")
    public UserResponse getUser(
            @PathVariable Integer id
    ) {

        return userService.getUserById(id);
    }

    // Create user
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(
            @Valid @RequestBody UserRequest request
    ) {

        return userService.createUser(request);
    }

    // Update user
    @PutMapping("/{id}")
    public UserResponse updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UserRequest request
    ) {

        return userService.updateUser(id, request);
    }

    // Delete user
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @PathVariable Integer id
    ) {

        userService.deleteUser(id);
    }
}