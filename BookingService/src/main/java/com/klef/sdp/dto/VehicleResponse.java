package com.klef.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {

    private Long vehicleId;

    private String vehicleNumber;

    private String model;

    private String type;

    private String status;

    private Double dailyRate;

    private Double pricePerKm;

    private Long driverId;

    private Long bookingId;
}