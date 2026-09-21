package com.klef.ms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.dto.VehicleRequest;
import com.klef.ms.dto.VehicleResponse;
import com.klef.ms.entity.VehicleStatus;
import com.klef.ms.service.VehicleService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/vehicle")
public class VehicleController {

    @Autowired
    private VehicleService service;

    @Value("${server.port}")
    private String port;

    @GetMapping("/")
    public String home() {
        return "Vehicle Service Project";
    }

    @PostMapping("/add")
    public ResponseEntity<VehicleResponse> addVehicle(@Valid @RequestBody VehicleRequest request) {
        return new ResponseEntity<>(service.addVehicle(request), HttpStatus.CREATED);
    }

    @GetMapping("/displayAll")
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        System.out.println("Vehicle Service instance running on port:" + port);
        return ResponseEntity.ok(service.getAllVehicles());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getVehicleById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(service.updateVehicle(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteVehicle(@PathVariable Long id) {
        service.deleteVehicle(id);
        return ResponseEntity.ok("Vehicle deleted successfully.");
    }

    @GetMapping("/displayByStatus/{status}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStatus(@PathVariable VehicleStatus status) {
        return ResponseEntity.ok(service.getVehiclesByStatus(status));
    }

    @GetMapping("/instance")
    public String instance() {
        return "Vehicle Service instance running on port:" + port;
    }
}