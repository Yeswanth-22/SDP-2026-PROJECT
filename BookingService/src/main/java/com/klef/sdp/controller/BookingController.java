package com.klef.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.service.BookingService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private BookingService service;

    // Home
    @GetMapping("/")
    public String home() {
        return "Booking Service Project";
    }

    // Create booking - USER only
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/add")
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request) {

        return new ResponseEntity<>(
                service.createBooking(request),
                HttpStatus.CREATED
        );
    }

    // Get all bookings - ADMIN and MANAGER
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/displayall")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {

        return ResponseEntity.ok(
                service.getAllBookings()
        );
    }

    // Get booking by ID
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'DRIVER')")
    @GetMapping("/display/{id}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getBookingById(id)
        );
    }

    // Get bookings by user
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    @GetMapping("/displaybyuser")
    public ResponseEntity<List<BookingResponse>> getBookingsByUserId(
            @RequestParam Long userid) {

        return ResponseEntity.ok(
                service.getBookingsByUserId(userid)
        );
    }

    // Update booking
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<BookingResponse> updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody BookingRequest request) {

        return ResponseEntity.ok(
                service.updateBooking(id, request)
        );
    }

    // Cancel booking
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteBooking(
            @PathVariable Long id) {

        service.cancelBooking(id);

        return ResponseEntity.ok(
                "Booking cancelled successfully."
        );
    }

    // Return vehicle
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    @PutMapping("/return/{id}")
    public ResponseEntity<BookingResponse> returnVehicle(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.returnVehicle(id)
        );
    }

    // Assign driver to an existing booking
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    @PutMapping("/assignDriver/{bookingId}/{driverId}")
    public ResponseEntity<BookingResponse> assignDriver(
            @PathVariable Long bookingId,
            @PathVariable Long driverId) {

        return ResponseEntity.ok(
                service.assignDriver(bookingId, driverId)
        );
    }

    // Start trip - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/startTrip/{bookingId}")
    public ResponseEntity<BookingResponse> startTrip(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                service.startTrip(bookingId)
        );
    }

    // Complete trip - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/completeTrip/{bookingId}")
    public ResponseEntity<BookingResponse> completeTrip(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                service.completeTrip(bookingId)
        );
    }
}