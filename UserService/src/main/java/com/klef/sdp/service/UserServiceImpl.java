package com.klef.sdp.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klef.sdp.client.VehicleClient;
import com.klef.sdp.dto.LoginRequest;
import com.klef.sdp.dto.UserRequest;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.dto.VehicleResponse;
import com.klef.sdp.entity.Role;
import com.klef.sdp.entity.User;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.exception.UnauthorizedException;
import com.klef.sdp.repository.UserRepository;
import com.klef.sdp.security.JwtUtil;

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

        Role role = Role.valueOf(
                request.getRole().toUpperCase());

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .contact(request.getContact())
                .role(role)
                .licenseNumber(
                        validateLicenseNumber(
                                role,
                                request.getLicenseNumber()))
                .status(request.getStatus())
                .driverAvailable(
                        role == Role.DRIVER &&
                        "ACTIVE".equalsIgnoreCase(request.getStatus()))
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
    public UserResponse updateUser(Long id, UserRequest request) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));

        Role previousRole = user.getRole();

        Role role = Role.valueOf(
                request.getRole().toUpperCase());

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setContact(request.getContact());
        user.setRole(role);

        user.setLicenseNumber(
                validateLicenseNumber(
                        role,
                        request.getLicenseNumber()));

        user.setStatus(request.getStatus());

        if (role != Role.DRIVER ||
                !"ACTIVE".equalsIgnoreCase(request.getStatus())) {

            user.setDriverAvailable(false);

        } else if (previousRole != Role.DRIVER) {

            user.setDriverAvailable(true);
        }

        User updatedUser = repository.save(user);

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
    public UserResponse userLogin(LoginRequest request) {

        User user = repository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new UnauthorizedException(
                    "Invalid email or password");
        }

        UserDetails userDetails =
                loadUserByUsername(user.getEmail());

        String token =
                jwtUtil.generateToken(userDetails);

        return mapToResponse(user, token);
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

        if (user.getRole() == Role.DRIVER) {
            user.setDriverAvailable(false);
        }

        repository.save(user);

        return "User deactivated successfully.";
    }

    @Override
    @CircuitBreaker(
            name = "VehicleService",
            fallbackMethod = "VehicleServiceFallback")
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

    // Validate driver before assigning a vehicle
    @Override
    public Boolean validateDriver(Long driverId) {

        User driver = repository
                .findByIdAndRole(driverId, Role.DRIVER)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Driver not found with ID: " + driverId));

        if (!"ACTIVE".equalsIgnoreCase(driver.getStatus())) {
            throw new IllegalArgumentException(
                    "Driver account is not active");
        }

        if (!Boolean.TRUE.equals(driver.getDriverAvailable())) {
            throw new IllegalArgumentException(
                    "Driver is currently unavailable");
        }

        return true;
    }

    // Update driver availability
    @Override
    public void updateDriverAvailability(
            Long driverId,
            Boolean available) {

        if (available == null) {
            throw new IllegalArgumentException(
                    "Availability value is required");
        }

        User driver = repository
                .findByIdAndRole(driverId, Role.DRIVER)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Driver not found with ID: " + driverId));

        if (!"ACTIVE".equalsIgnoreCase(driver.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot update availability of an inactive driver");
        }

        driver.setDriverAvailable(available);

        repository.save(driver);
    }

    // Load user details for Spring Security
    @Override
    public UserDetails loadUserByUsername(String username) {

        User user = repository.findByEmail(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found with email: " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(
                        new SimpleGrantedAuthority(
                                "ROLE_" + user.getRole().name()))
                .build();
    }

    // Validate driving license for DRIVER role
    private String validateLicenseNumber(
            Role role,
            String licenseNumber) {

        if (role == Role.DRIVER) {

            if (licenseNumber == null ||
                    licenseNumber.isBlank()) {

                throw new IllegalArgumentException(
                        "License Number is required for DRIVER");
            }

            return licenseNumber.trim();
        }

        return null;
    }

    private UserResponse mapToResponse(User user) {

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
                .licenseNumber(user.getLicenseNumber())
                .status(user.getStatus())
                .driverAvailable(user.getDriverAvailable())
                .token(token)
                .build();
    }
}