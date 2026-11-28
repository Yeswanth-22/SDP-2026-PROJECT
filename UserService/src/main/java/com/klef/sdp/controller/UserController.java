package com.klef.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.sdp.dto.LoginRequest;
import com.klef.sdp.dto.UserRequest;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.dto.VehicleResponse;
import com.klef.sdp.service.UserService;

import jakarta.validation.Valid;

@CrossOrigin("*")
@RestController
@Validated
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService service;

    // Public
    @GetMapping("/")
    public String home() {
        return "DriveEase User Service";
    }

    // Public
    @GetMapping("/test")
    public String test() {
        return "User Service Test API Call";
    }

    // Public - Registration
    @PostMapping("/add")
    public ResponseEntity<UserResponse> saveUser(
            @Valid @RequestBody UserRequest request) {

        return new ResponseEntity<>(
                service.saveUser(request),
                HttpStatus.CREATED
        );
    }

    // ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/displayall")
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                service.getAllUsers());
    }

    // ADMIN, MANAGER, USER
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    @GetMapping("/display/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getUserById(id));
    }

    // ADMIN, MANAGER, USER
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {

        return ResponseEntity.ok(
                service.updateUser(id, request)
        );
    }

    // ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.deleteUser(id)
        );
    }

    // ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/activate/{id}")
    public ResponseEntity<String> activateUser(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.activateUser(id)
        );
    }

    // ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/deactivate/{id}")
    public ResponseEntity<String> deactivateUser(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.deactivateUser(id)
        );
    }

    // Public - Login
    @PostMapping("/login")
    public ResponseEntity<UserResponse> userLogin(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                service.userLogin(request)
        );
    }

    // ADMIN, MANAGER, USER
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    @GetMapping("/vehicles")
    public ResponseEntity<List<VehicleResponse>> displayAllVehicles() {

        return ResponseEntity.ok(
                service.displayAllVehicles()
        );
    }

    // ADMIN and MANAGER - Validate driver
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @GetMapping("/driver/{driverId}/validate")
    public ResponseEntity<Boolean> validateDriver(
            @PathVariable Long driverId) {

        return ResponseEntity.ok(
                service.validateDriver(driverId)
        );
    }

    // ADMIN and MANAGER - Update driver availability
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @PutMapping("/driver/{driverId}/availability/{available}")
    public ResponseEntity<String> updateDriverAvailability(
            @PathVariable Long driverId,
            @PathVariable Boolean available) {

        service.updateDriverAvailability(
                driverId,
                available);

        return ResponseEntity.ok(
                "Driver availability updated successfully.");
    }
}