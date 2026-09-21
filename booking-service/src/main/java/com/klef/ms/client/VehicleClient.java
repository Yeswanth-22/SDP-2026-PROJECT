package com.klef.ms.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.ms.dto.VehicleResponse;

@FeignClient(name = "VehicleService")
public interface VehicleClient {

    @GetMapping("/vehicle/display/{id}")
    VehicleResponse getVehicle(
            @PathVariable("id") Long id);

    @PutMapping("/vehicle/status/{id}")
    VehicleResponse updateStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") String status);
}
