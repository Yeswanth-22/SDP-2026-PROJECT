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

        validateDates(request);

        String authorization = getAuthorizationHeader();

        UserResponse user = userClient.getUserById(
                authorization,
                request.getUserId());

        VehicleResponse vehicle = vehicleClient.getVehicle(
                authorization,
                request.getVehicleId());

        long days = calculateRentalDays(request);

        System.out.println("Vehicle ID: " + vehicle.getId());
        System.out.println("Daily Rate: " + vehicle.getDailyRate());
        System.out.println("Rental Days: " + days);

        double totalAmount = vehicle.getDailyRate() * days;

        System.out.println("Total Amount: " + totalAmount);

        Booking booking = Booking.builder()
                .userId(user.getId())
                .vehicleId(vehicle.getId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(BookingStatus.RESERVED)
                .totalAmount(totalAmount)
                .build();

        Booking savedBooking = repository.save(booking);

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
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with id : " + id));

        return mapToResponse(booking);
    }

    @Override
    public BookingResponse updateBooking(Long id, BookingRequest request) {

        validateDates(request);

        Booking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with id : " + id));

        String authorization = getAuthorizationHeader();

        VehicleResponse vehicle = vehicleClient.getVehicle(
                authorization,
                request.getVehicleId());

        UserResponse user = userClient.getUserById(
                authorization,
                request.getUserId());

        long days = calculateRentalDays(request);

        double totalAmount = vehicle.getDailyRate() * days;

        booking.setUserId(user.getId());
        booking.setVehicleId(vehicle.getId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setStatus(BookingStatus.RESERVED);
        booking.setTotalAmount(totalAmount);

        Booking updatedBooking = repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    @Override
    public void cancelBooking(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with id : " + id));

        booking.setStatus(BookingStatus.CANCELLED);
        repository.save(booking);
    }

    @Override
    public List<BookingResponse> getBookingsByUserId(Long userId) {
        return repository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse returnVehicle(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with id : " + id));

        booking.setStatus(BookingStatus.RETURNED);

        Booking updatedBooking = repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    private long calculateRentalDays(BookingRequest request) {

        long days = ChronoUnit.DAYS.between(
                request.getStartDate(),
                request.getEndDate());

        if (days <= 0) {
            throw new IllegalArgumentException(
                    "End date must be after start date");
        }

        return days;
    }

    private void validateDates(BookingRequest request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }
    }

    private BookingResponse mapToResponse(Booking booking) {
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

    private String getAuthorizationHeader() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            return null;
        }

        return attributes.getRequest().getHeader("Authorization");
    }
}
