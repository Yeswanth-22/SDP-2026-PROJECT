package com.klef.ms.dto;

import com.klef.ms.entity.VehicleStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehicleResponse {
    private Long id;
    private String vehicleNumber;
    private String model;
    private String type;
    private VehicleStatus status;
    private Double dailyRate;
}