package com.klef.ms.service;

import java.util.List;

import com.klef.ms.dto.BookingRequest;
import com.klef.ms.dto.BookingResponse;

public interface BookingService {

    BookingResponse createBooking(BookingRequest request);

    List<BookingResponse> getAllBookings();

    BookingResponse getBookingById(Long id);

    BookingResponse updateBooking(Long id, BookingRequest request);

    void cancelBooking(Long id);

    List<BookingResponse> getBookingsByUserId(Long userId);

    BookingResponse returnVehicle(Long id);
}