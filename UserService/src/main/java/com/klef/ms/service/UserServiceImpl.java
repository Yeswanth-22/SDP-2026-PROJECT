package com.klef.ms.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.client.VehicleClient;
import com.klef.ms.dto.LoginRequest;
import com.klef.ms.dto.UserRequest;
import com.klef.ms.dto.UserResponse;
import com.klef.ms.dto.VehicleResponse;
import com.klef.ms.entity.Role;
import com.klef.ms.entity.User;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.repository.UserRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    private final VehicleClient vehicleClient;

    @Override
    public UserResponse saveUser(UserRequest request) {

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .contact(request.getContact())
                .role(Role.valueOf(request.getRole()))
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
    public UserResponse updateUser(Long id, UserRequest request) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setContact(request.getContact());
        user.setRole(Role.valueOf(request.getRole()));
        user.setLicenseNumber(request.getLicenseNumber());
        user.setStatus(request.getStatus());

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
                        new ResourceNotFoundException(
                                "User not found with email: "
                                        + request.getEmail()));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return mapToResponse(user);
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

        System.out.println("Vehicle data received successfully");
        System.out.println(vehicles);

        return vehicles;
    }

    public List<VehicleResponse> VehicleServiceFallback(
            Throwable throwable) {

        System.out.println("=========================================");
        System.out.println("Vehicle Service is Unavailable");
        System.out.println("Circuit Breaker Fallback executed");
        System.out.println("=========================================");

        return Collections.emptyList();
    }

    private UserResponse mapToResponse(User user) {

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .contact(user.getContact())
                .role(user.getRole().name())
                .licenseNumber(user.getLicenseNumber())
                .status(user.getStatus())
                .build();
    }
}