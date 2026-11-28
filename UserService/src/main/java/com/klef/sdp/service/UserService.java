package com.klef.sdp.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;

import com.klef.sdp.dto.LoginRequest;
import com.klef.sdp.dto.UserRequest;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.dto.VehicleResponse;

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

    // Driver management
    Boolean validateDriver(Long driverId);

    void updateDriverAvailability(
            Long driverId,
            Boolean available);

    // Used by JwtFilter
    UserDetails loadUserByUsername(
            String username);
}