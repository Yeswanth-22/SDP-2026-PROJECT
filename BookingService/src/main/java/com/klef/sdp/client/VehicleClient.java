package com.klef.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.sdp.dto.VehicleResponse;

@FeignClient(name = "VehicleService")
public interface VehicleClient {

    // Get Vehicle Details
    @GetMapping("/vehicle/display/{id}")
    VehicleResponse getVehicle(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") Long id);

    // Update Vehicle Status
    @PutMapping("/vehicle/status/{id}")
    VehicleResponse updateStatus(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") Long id,
            @RequestParam("status") String status);
}