package com.klef.sdp.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private TripStatus tripStatus = TripStatus.NOT_ASSIGNED;
}