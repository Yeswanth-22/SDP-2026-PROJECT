package com.klef.ms.service;

import java.util.List;

import com.klef.ms.dto.VehicleRequest;
import com.klef.ms.dto.VehicleResponse;
import com.klef.ms.entity.VehicleStatus;

public interface VehicleService {

    VehicleResponse addVehicle(VehicleRequest request);

    List<VehicleResponse> getAllVehicles();

    VehicleResponse getVehicleById(Long id);

    VehicleResponse updateVehicle(Long id, VehicleRequest request);

    void deleteVehicle(Long id);

    List<VehicleResponse> getVehiclesByStatus(VehicleStatus status);
}
