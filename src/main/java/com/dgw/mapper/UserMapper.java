
package com.dgw.mapper;

import com.dgw.dto.request.UserRequest;
import com.dgw.dto.response.UserResponse;
import com.dgw.entity.Address;
import com.dgw.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequest request, Address address) {

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());

        user.setAddress(address);

        return user;
    }

    public void updateEntity(
            User user,
            UserRequest request,
            Address address
    ) {

        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());

        user.setAddress(address);
    }

    public UserResponse toResponse(User user) {

        UserResponse response = new UserResponse();

        response.setUserId(user.getUserId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setBalance(user.getBalance());
        response.setCreatedAt(user.getCreatedAt());

        Address address = user.getAddress();

        if (address != null) {
            response.setAddressId(address.getAddressId());
            response.setStreet(address.getStreet());
            response.setCity(address.getCity());
            response.setState(address.getState());
            response.setPostalCode(address.getPostalCode());
            response.setCountry(address.getCountry());
        }

        return response;
    }
}
