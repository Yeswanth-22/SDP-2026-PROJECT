package com.klef.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.klef.sdp.dto.BookingResponse;

// Connects to Booking Service via Eureka to validate booking details
@FeignClient(name = "BookingService")
public interface BookingClient {

    // Get booking by ID - used to validate booking existence and status
    @GetMapping("/booking/display/{id}")
    BookingResponse getBookingById(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") Long id);
}

