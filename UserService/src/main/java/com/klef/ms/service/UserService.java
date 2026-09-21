package com.klef.ms.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;

import com.klef.ms.dto.LoginRequest;
import com.klef.ms.dto.UserRequest;
import com.klef.ms.dto.UserResponse;
import com.klef.ms.dto.VehicleResponse;

public interface UserService {

    UserResponse saveUser(UserRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(
            Long id,
            UserRequest request);

    String deleteUser(Long id);

    UserResponse userLogin(
            LoginRequest request);

    String activateUser(Long id);

    String deactivateUser(Long id);

    List<VehicleResponse> displayAllVehicles();

    // Used by JwtFilter
    UserDetails loadUserByUsername(
            String username);
}