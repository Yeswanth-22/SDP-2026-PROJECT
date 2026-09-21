package com.klef.ms.service;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.client.UserClient;
import com.klef.ms.client.VehicleClient;
import com.klef.ms.dto.BookingRequest;
import com.klef.ms.dto.BookingResponse;
import com.klef.ms.dto.UserResponse;
import com.klef.ms.dto.VehicleResponse;
import com.klef.ms.entity.Booking;
import com.klef.ms.entity.BookingStatus;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.repository.BookingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository repository;

    private final UserClient userClient;

    private final VehicleClient vehicleClient;

    @Override
    public BookingResponse createBooking(BookingRequest request) {

        UserResponse user =
                userClient.getUserById(request.getUserId());

        VehicleResponse vehicle =
                vehicleClient.getVehicle(request.getVehicleId());

        long days = Duration.between(
                request.getStartDate(),
                request.getEndDate()).toDays();

        Booking booking = Booking.builder()
                .userId(user.getId())
                .vehicleId(vehicle.getId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(BookingStatus.RESERVED)
                .totalAmount(
                        vehicle.getDailyRate() * days)
                .build();

        Booking savedBooking =
                repository.save(booking);

        return mapToResponse(savedBooking);
    }

    @Override
    public List<BookingResponse> getAllBookings() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse getBookingById(Long id) {

        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id));

        return mapToResponse(booking);
    }

    @Override
    public BookingResponse updateBooking(
            Long id,
            BookingRequest request) {

        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id));

        VehicleResponse vehicle =
                vehicleClient.getVehicle(
                        request.getVehicleId());

        UserResponse user =
                userClient.getUserById(
                        request.getUserId());

        long days = Duration.between(
                request.getStartDate(),
                request.getEndDate()).toDays();

        booking.setUserId(user.getId());
        booking.setVehicleId(vehicle.getId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setStatus(BookingStatus.RESERVED);
        booking.setTotalAmount(
                vehicle.getDailyRate() * days);

        Booking updatedBooking =
                repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    @Override
    public void cancelBooking(Long id) {

        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id));

        booking.setStatus(BookingStatus.CANCELLED);

        repository.save(booking);
    }

    @Override
    public List<BookingResponse> getBookingsByUserId(
            Long userId) {

        return repository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse returnVehicle(Long id) {

        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id));

        booking.setStatus(BookingStatus.RETURNED);

        Booking updatedBooking =
                repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    private BookingResponse mapToResponse(
            Booking booking) {

        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .vehicleId(booking.getVehicleId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .status(booking.getStatus())
                .totalAmount(booking.getTotalAmount())
                .build();
    }
}