package com.klef.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.klef.sdp.dto.VehicleResponse;

@FeignClient(name = "VehicleService")
public interface VehicleClient {

    @GetMapping("/vehicle/displayAll")
    List<VehicleResponse> getAllVehicles();
}