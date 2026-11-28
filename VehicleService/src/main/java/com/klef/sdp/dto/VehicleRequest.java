package com.klef.sdp.dto;

import com.klef.sdp.entity.VehicleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class VehicleRequest {

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNumber;

    @NotBlank(message = "Model is required")
    private String model;

    @NotBlank(message = "Type is required")
    private String type;

    @NotNull(message = "Status is required")
    private VehicleStatus status;

    @NotNull(message = "Daily rate is required")
    @Positive(message = "Daily rate must be positive")
    private Double dailyRate;

    @NotNull(message = "Price per km is required")
    @Positive(message = "Price per km must be positive")
    private Double pricePerKm;
}