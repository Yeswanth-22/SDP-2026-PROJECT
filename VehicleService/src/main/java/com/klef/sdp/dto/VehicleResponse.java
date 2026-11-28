package com.klef.sdp.dto;

import com.klef.sdp.entity.VehicleStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehicleResponse {

    private Long vehicleId;
    private String vehicleNumber;
    private String model;
    private String type;
    private VehicleStatus status;
    private Double dailyRate;
    private Double pricePerKm;
}