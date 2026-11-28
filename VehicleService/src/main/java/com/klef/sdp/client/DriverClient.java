package com.klef.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "UserService")
public interface DriverClient {

    // Validate whether the driver exists and is available
    @GetMapping("/user/driver/{driverId}/validate")
    Boolean validateDriver(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("driverId") Long driverId);

    // Update driver availability
    @PutMapping("/user/driver/{driverId}/availability/{available}")
    void updateDriverAvailability(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("driverId") Long driverId,
            @PathVariable("available") Boolean available);
}