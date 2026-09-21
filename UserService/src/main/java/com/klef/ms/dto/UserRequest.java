package com.klef.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid Email")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Contact Number")
    private String contact;

    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "ADMIN|MANAGER|USER",
        message = "Role must be one of ADMIN, MANAGER, USER"
    )
    @Schema(
        description = "User role",
        allowableValues = {"ADMIN", "MANAGER", "USER"},
        example = "USER"
    )
    private String role;

    @NotBlank(message = "License Number is required")
    private String licenseNumber;

    @NotBlank(message = "Status is required")
    @Pattern(
        regexp = "ACTIVE|INACTIVE",
        message = "Status must be ACTIVE or INACTIVE"
    )
    @Schema(
        description = "User status",
        allowableValues = {"ACTIVE", "INACTIVE"},
        example = "ACTIVE"
    )
    private String status;
}