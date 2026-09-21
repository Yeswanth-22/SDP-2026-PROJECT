package com.klef.ms.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.klef.ms.dto.VehicleResponse;

@FeignClient(name = "VehicleService")
public interface VehicleClient {

    @GetMapping("/vehicle/displayAll")
    List<VehicleResponse> getAllVehicles();
}