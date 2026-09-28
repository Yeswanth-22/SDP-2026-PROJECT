package com.klef.sdp.dto;

import java.time.LocalDate;

import com.klef.sdp.entity.BookingStatus;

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

    private LocalDate startDate;

    private LocalDate endDate;

    private BookingStatus status;

    private Double totalAmount;
}