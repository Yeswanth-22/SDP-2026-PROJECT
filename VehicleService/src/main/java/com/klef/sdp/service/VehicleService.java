package com.klef.sdp.service;

import java.util.List;

import com.klef.sdp.dto.VehicleRequest;
import com.klef.sdp.dto.VehicleResponse;
import com.klef.sdp.entity.VehicleStatus;

public interface VehicleService {

    VehicleResponse addVehicle(VehicleRequest request);

    List<VehicleResponse> getAllVehicles();

    VehicleResponse getVehicleById(Long id);

    VehicleResponse updateVehicle(Long id, VehicleRequest request);

    void deleteVehicle(Long id);

    List<VehicleResponse> getVehiclesByStatus(VehicleStatus status);

    // Status update (called by Booking Service via Feign)
    VehicleResponse updateVehicleStatus(Long vehicleId, String status);
}