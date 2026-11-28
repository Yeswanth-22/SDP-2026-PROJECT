package com.klef.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.sdp.dto.VehicleRequest;
import com.klef.sdp.dto.VehicleResponse;
import com.klef.sdp.entity.Vehicle;
import com.klef.sdp.entity.VehicleStatus;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.repository.VehicleRepository;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepository repository;

    // Add Vehicle
    @Override
    public VehicleResponse addVehicle(VehicleRequest request) {

        Vehicle vehicle = Vehicle.builder()
                .vehicleNumber(request.getVehicleNumber())
                .model(request.getModel())
                .type(request.getType())
                .status(request.getStatus())
                .dailyRate(request.getDailyRate())
                .pricePerKm(request.getPricePerKm())
                .build();

        return mapToResponse(repository.save(vehicle));
    }

    // Get All Vehicles
    @Override
    public List<VehicleResponse> getAllVehicles() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Get Vehicle By ID
    @Override
    public VehicleResponse getVehicleById(Long id) {

        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with id : " + id));

        return mapToResponse(vehicle);
    }

    // Update Vehicle
    @Override
    public VehicleResponse updateVehicle(
            Long id,
            VehicleRequest request) {

        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with id : " + id));

        vehicle.setVehicleNumber(request.getVehicleNumber());
        vehicle.setModel(request.getModel());
        vehicle.setType(request.getType());
        vehicle.setStatus(request.getStatus());
        vehicle.setDailyRate(request.getDailyRate());
        vehicle.setPricePerKm(request.getPricePerKm());

        return mapToResponse(repository.save(vehicle));
    }

    // Delete Vehicle
    @Override
    public void deleteVehicle(Long id) {

        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with id : " + id));

        repository.delete(vehicle);
    }

    // Get Vehicles By Status
    @Override
    public List<VehicleResponse> getVehiclesByStatus(
            VehicleStatus status) {

        return repository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Update Vehicle Status
    @Override
    public VehicleResponse updateVehicleStatus(
            Long vehicleId,
            String status) {

        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Invalid vehicle ID");
        }

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Vehicle status is required");
        }

        Vehicle vehicle = repository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with id : " + vehicleId));

        try {
            vehicle.setStatus(
                    VehicleStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid vehicle status: " + status
                    + ". Valid values: AVAILABLE, RESERVED, RENTED, MAINTENANCE");
        }

        return mapToResponse(repository.save(vehicle));
    }

    // Convert Vehicle Entity To Response DTO
    private VehicleResponse mapToResponse(Vehicle vehicle) {

        return VehicleResponse.builder()
                .vehicleId(vehicle.getVehicleId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .model(vehicle.getModel())
                .type(vehicle.getType())
                .status(vehicle.getStatus())
                .dailyRate(vehicle.getDailyRate())
                .pricePerKm(vehicle.getPricePerKm())
                .build();
    }
}