package com.klef.sdp.service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.klef.sdp.client.UserClient;
import com.klef.sdp.client.VehicleClient;
import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.dto.VehicleResponse;
import com.klef.sdp.entity.Booking;
import com.klef.sdp.entity.BookingStatus;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.repository.BookingRepository;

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

        // Get JWT from incoming request
        String authorization = getAuthorizationHeader();

        // Send same JWT to User Service
        UserResponse user =
                userClient.getUserById(
                        authorization,
                        request.getUserId());

        // Send same JWT to Vehicle Service
        VehicleResponse vehicle =
                vehicleClient.getVehicle(
                        authorization,
                        request.getVehicleId());

        long days = ChronoUnit.DAYS.between(
                request.getStartDate(),
                request.getEndDate());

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

        // Get JWT from incoming request
        String authorization = getAuthorizationHeader();

        // Send same JWT to Vehicle Service
        VehicleResponse vehicle =
                vehicleClient.getVehicle(
                        authorization,
                        request.getVehicleId());

        // Send same JWT to User Service
        UserResponse user =
                userClient.getUserById(
                        authorization,
                        request.getUserId());

        long days = ChronoUnit.DAYS.between(
                request.getStartDate(),
                request.getEndDate());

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

    // Get JWT from the request sent to Booking Service
    private String getAuthorizationHeader() {

        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            return null;
        }

        return attributes
                .getRequest()
                .getHeader("Authorization");
    }
}