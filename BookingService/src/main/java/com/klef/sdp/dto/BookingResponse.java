package com.klef.sdp.dto;

import java.time.LocalDate;

import com.klef.sdp.entity.BookingStatus;
import com.klef.sdp.entity.TripStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {

    private Long id;

    private Long userId;

    private Long vehicleId;

    private Long driverId;

    private LocalDate startDate;

    private LocalDate endDate;

    private String source;

    private String destination;

    private Double tripCost;

    private Integer numberOfPassengers;

    private BookingStatus status;

    private TripStatus tripStatus;
}