
package com.dgw.service.impl;

import com.dgw.dto.request.UserRequest;
import com.dgw.dto.response.UserResponse;
import com.dgw.entity.Address;
import com.dgw.entity.User;
import com.dgw.exception.InvalidRequestException;
import com.dgw.exception.ResourceNotFoundException;
import com.dgw.mapper.UserMapper;
import com.dgw.repository.AddressRepository;
import com.dgw.repository.UserRepository;
import com.dgw.service.UserService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(
            UserRepository userRepository,
            AddressRepository addressRepository,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> searchUsers(
            String keyword,
            Pageable pageable
    ) {
        String normalizedKeyword =
                keyword == null ? "" : keyword.trim();

        return userRepository
                .searchUsers(normalizedKeyword, pageable)
                .map(userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Integer userId) {

        User user = userRepository
                .findByIdWithAddress(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse createUser(UserRequest request) {

        String email = request.getEmail().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new InvalidRequestException(
                    "A user with this email already exists"
            );
        }

        Address address = resolveAddress(request);

        User user = userMapper.toEntity(request, address);

        user.setBalance(BigDecimal.ZERO);
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponse updateUser(
            Integer userId,
            UserRequest request
    ) {

        User user = userRepository
                .findByIdWithAddress(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        String email = request.getEmail().trim();

        if (userRepository.existsByEmailIgnoreCaseAndUserIdNot(
                email,
                userId
        )) {
            throw new InvalidRequestException(
                    "Another user already uses this email"
            );
        }

        Address address = resolveAddress(request);

        userMapper.updateEntity(user, request, address);

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);
    }

    @Override
    public void deleteUser(Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        userRepository.delete(user);
    }

    private Address resolveAddress(UserRequest request) {

        String street = request.getStreet().trim();
        String city = request.getCity().trim();
        String state = request.getState().trim();

        String postalCode = request.getPostalCode() == null
                ? ""
                : request.getPostalCode().trim();

        String country = request.getCountry().trim();

        return addressRepository.findMatchingAddress(
                street,
                city,
                state,
                postalCode,
                country
        ).orElseGet(() -> {

            Address address = new Address();

            address.setStreet(street);
            address.setCity(city);
            address.setState(state);

            address.setPostalCode(
                    postalCode.isEmpty() ? null : postalCode
            );

            address.setCountry(country);

            return addressRepository.save(address);
        });
    }
}
