package com.klef.sdp.service;

import java.util.List;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;

public interface BookingService {

    // Existing booking operations
    BookingResponse createBooking(BookingRequest request);

    List<BookingResponse> getAllBookings();

    BookingResponse getBookingById(Long id);

    BookingResponse updateBooking(Long id, BookingRequest request);

    void cancelBooking(Long id);

    List<BookingResponse> getBookingsByUserId(Long userId);

    BookingResponse returnVehicle(Long id);

    // New driver and trip operations
    BookingResponse assignDriver(Long bookingId, Long driverId);

    BookingResponse startTrip(Long bookingId);

    BookingResponse completeTrip(Long bookingId);
}