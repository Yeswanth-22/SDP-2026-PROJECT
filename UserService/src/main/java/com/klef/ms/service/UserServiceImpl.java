package com.klef.ms.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klef.ms.client.VehicleClient;
import com.klef.ms.dto.LoginRequest;
import com.klef.ms.dto.UserRequest;
import com.klef.ms.dto.UserResponse;
import com.klef.ms.dto.VehicleResponse;
import com.klef.ms.entity.Role;
import com.klef.ms.entity.User;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.exception.UnauthorizedException;
import com.klef.ms.repository.UserRepository;
import com.klef.ms.security.JwtUtil;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    private final VehicleClient vehicleClient;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    @Override
    public UserResponse saveUser(UserRequest request) {

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())

                // Encrypt password before saving
                .password(
                        passwordEncoder.encode(
                                request.getPassword()))

                .contact(request.getContact())
                .role(Role.valueOf(
                        request.getRole().toUpperCase()))
                .licenseNumber(request.getLicenseNumber())
                .status(request.getStatus())
                .build();

        User savedUser = repository.save(user);

        return mapToResponse(savedUser);
    }

    @Override
    public List<UserResponse> getAllUsers() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));

        return mapToResponse(user);
    }

    @Override
    public UserResponse updateUser(
            Long id,
            UserRequest request) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        // Encrypt new password before updating
        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()));

        user.setContact(request.getContact());

        user.setRole(
                Role.valueOf(
                        request.getRole().toUpperCase()));

        user.setLicenseNumber(
                request.getLicenseNumber());

        user.setStatus(
                request.getStatus());

        User updatedUser =
                repository.save(user);

        return mapToResponse(updatedUser);
    }

    @Override
    public String deleteUser(Long id) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));

        repository.delete(user);

        return "User deleted successfully.";
    }

    @Override
    public UserResponse userLogin(
            LoginRequest request) {

        User user = repository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid email or password"));

        // Compare entered password with BCrypt password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new UnauthorizedException(
                    "Invalid email or password");
        }

        // Load Spring Security UserDetails
        UserDetails userDetails =
                loadUserByUsername(
                        user.getEmail());

        // Generate JWT
        String token =
                jwtUtil.generateToken(
                        userDetails);

        return mapToResponse(
                user,
                token);
    }

    @Override
    public String activateUser(Long id) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));

        user.setStatus("ACTIVE");

        repository.save(user);

        return "User activated successfully.";
    }

    @Override
    public String deactivateUser(Long id) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));

        user.setStatus("INACTIVE");

        repository.save(user);

        return "User deactivated successfully.";
    }

    @Override
    @CircuitBreaker(
            name = "VehicleService",
            fallbackMethod = "VehicleServiceFallback"
    )
    public List<VehicleResponse> displayAllVehicles() {

        List<VehicleResponse> vehicles =
                vehicleClient.getAllVehicles();

        System.out.println(
                "Vehicle data received successfully");

        System.out.println(vehicles);

        return vehicles;
    }

    public List<VehicleResponse> VehicleServiceFallback(
            Throwable throwable) {

        System.out.println(
                "=========================================");

        System.out.println(
                "Vehicle Service is Unavailable");

        System.out.println(
                "Circuit Breaker Fallback executed");

        System.out.println(
                "=========================================");

        return Collections.emptyList();
    }

    // Load user details for Spring Security
    @Override
    public UserDetails loadUserByUsername(
            String username) {

        User user = repository
                .findByEmail(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found with email: "
                                        + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(
                        new SimpleGrantedAuthority(
                                "ROLE_"
                                + user.getRole().name()))
                .build();
    }

    private UserResponse mapToResponse(
            User user) {

        return mapToResponse(user, null);
    }

    private UserResponse mapToResponse(
            User user,
            String token) {

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .contact(user.getContact())
                .role(user.getRole().name())
                .licenseNumber(
                        user.getLicenseNumber())
                .status(user.getStatus())
                .token(token)
                .build();
    }
}