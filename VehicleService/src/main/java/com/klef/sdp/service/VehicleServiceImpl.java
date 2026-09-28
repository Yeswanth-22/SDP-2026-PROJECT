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

    @Override
    public VehicleResponse addVehicle(VehicleRequest request) {
        Vehicle vehicle = Vehicle.builder()
                .vehicleNumber(request.getVehicleNumber())
                .model(request.getModel())
                .type(request.getType())
                .status(request.getStatus())
                .dailyRate(request.getDailyRate())
                .build();

        return mapToResponse(repository.save(vehicle));
    }

    @Override
    public List<VehicleResponse> getAllVehicles() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleResponse getVehicleById(Long id) {
        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id : " + id));
        return mapToResponse(vehicle);
    }

    @Override
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id : " + id));

        vehicle.setVehicleNumber(request.getVehicleNumber());
        vehicle.setModel(request.getModel());
        vehicle.setType(request.getType());
        vehicle.setStatus(request.getStatus());
        vehicle.setDailyRate(request.getDailyRate());

        return mapToResponse(repository.save(vehicle));
    }

    @Override
    public void deleteVehicle(Long id) {
        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id : " + id));
        repository.delete(vehicle);
    }

    @Override
    public List<VehicleResponse> getVehiclesByStatus(VehicleStatus status) {
        return repository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private VehicleResponse mapToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .model(vehicle.getModel())
                .type(vehicle.getType())
                .status(vehicle.getStatus())
                .dailyRate(vehicle.getDailyRate())
                .build();
    }
}