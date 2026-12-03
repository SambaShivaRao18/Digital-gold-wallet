package com.dgw.service;

import com.dgw.dto.request.UserRequest;
import com.dgw.dto.response.UserResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    Page<UserResponse> searchUsers(
            String keyword,
            Pageable pageable
    );

    UserResponse getUserById(Integer userId);

    UserResponse createUser(UserRequest request);

    UserResponse updateUser(
            Integer userId,
            UserRequest request
    );

    void deleteUser(Integer userId);
}