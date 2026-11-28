package com.klef.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Used by BookingClient to receive booking details from Booking Service
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {

    private Long id;

    private Long userId;

    private Long vehicleId;

    private String startDate;

    private String endDate;

    // Booking status: RESERVED, RETURNED, CANCELLED
    private String status;

    private Double totalAmount;
}

