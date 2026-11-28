package com.klef.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Used by DriverClient to receive user/driver details from User Service
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private String contact;

    // Role: ADMIN, MANAGER, USER, DRIVER
    private String role;

    private String licenseNumber;

    // Status: ACTIVE, INACTIVE
    private String status;
}

