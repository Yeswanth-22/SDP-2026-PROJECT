package com.klef.sdp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private String contact;

    private String role;

    private String licenseNumber;

    private String status;

    private Boolean driverAvailable;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;
}