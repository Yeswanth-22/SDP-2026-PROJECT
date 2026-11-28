package com.klef.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import com.klef.sdp.entity.TripStatus;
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

    // Create Booking
    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {

        validateBooking(request);

        String authorization = getAuthorizationHeader();

        // Validate User
        UserResponse user = userClient.getUserById(
                authorization,
                request.getUserId());

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Validate Vehicle
        VehicleResponse vehicle = vehicleClient.getVehicle(
                authorization,
                request.getVehicleId());

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found");
        }

        if (!"AVAILABLE".equalsIgnoreCase(vehicle.getStatus())) {
            throw new IllegalArgumentException(
                    "Vehicle is not available");
        }

        // Check overlapping bookings
        List<Booking> overlappingBookings =
                repository.findOverlappingBookings(
                        vehicle.getVehicleId(),
                        request.getStartDate(),
                        request.getEndDate(),
                        BookingStatus.RESERVED);

        if (!overlappingBookings.isEmpty()) {
            throw new IllegalArgumentException(
                    "Vehicle is already booked for these dates");
        }

        // Calculate Trip Cost
        double tripCost =
                request.getDistanceKm() * vehicle.getPricePerKm();

        // Create Booking
        Booking booking = Booking.builder()
                .userId(user.getId())
                .vehicleId(vehicle.getVehicleId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .source(request.getSource())
                .destination(request.getDestination())
                .tripCost(tripCost)
                .numberOfPassengers(request.getNumberOfPassengers())
                .status(BookingStatus.RESERVED)
                .driverId(null)
                .tripStatus(TripStatus.NOT_ASSIGNED)
                .build();

        Booking savedBooking = repository.save(booking);

        // Update Vehicle Status
        vehicleClient.updateStatus(
                authorization,
                vehicle.getVehicleId(),
                "RESERVED");

        return mapToResponse(savedBooking);
    }

    // Get All Bookings
    @Override
    public List<BookingResponse> getAllBookings() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Get Booking By ID
    @Override
    public BookingResponse getBookingById(Long id) {

        Booking booking = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + id));

        return mapToResponse(booking);
    }

    // Update Booking
    @Override
    @Transactional
    public BookingResponse updateBooking(
            Long id,
            BookingRequest request) {

        validateBooking(request);

        Booking booking = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + id));

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new IllegalArgumentException(
                    "Only reserved bookings can be updated");
        }

        String authorization = getAuthorizationHeader();

        UserResponse user = userClient.getUserById(
                authorization,
                request.getUserId());

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Keep the existing vehicle
        VehicleResponse vehicle = vehicleClient.getVehicle(
                authorization,
                booking.getVehicleId());

        List<Booking> overlappingBookings =
                repository.findOverlappingBookings(
                        booking.getVehicleId(),
                        request.getStartDate(),
                        request.getEndDate(),
                        BookingStatus.RESERVED);

        boolean conflict = overlappingBookings.stream()
                .anyMatch(existing ->
                        !existing.getId().equals(booking.getId()));

        if (conflict) {
            throw new IllegalArgumentException(
                    "Vehicle is already booked for these dates");
        }

        double tripCost =
                request.getDistanceKm() * vehicle.getPricePerKm();

        booking.setUserId(user.getId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setSource(request.getSource());
        booking.setDestination(request.getDestination());
        booking.setNumberOfPassengers(
                request.getNumberOfPassengers());
        booking.setTripCost(tripCost);

        Booking updatedBooking = repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    // Cancel Booking
    @Override
    @Transactional
    public void cancelBooking(Long id) {

        Booking booking = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + id));

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new IllegalArgumentException(
                    "Only reserved bookings can be cancelled");
        }

        if (booking.getTripStatus() == TripStatus.STARTED) {
            throw new IllegalArgumentException(
                    "A started trip cannot be cancelled");
        }

        String authorization = getAuthorizationHeader();

        // Make Vehicle Available
        vehicleClient.updateStatus(
                authorization,
                booking.getVehicleId(),
                "AVAILABLE");

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setTripStatus(TripStatus.CANCELLED);

        repository.save(booking);
    }

    // Get Bookings By User ID
    @Override
    public List<BookingResponse> getBookingsByUserId(Long userId) {

        return repository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Return Vehicle
    @Override
    @Transactional
    public BookingResponse returnVehicle(Long id) {

        Booking booking = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + id));

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new IllegalArgumentException(
                    "Only reserved bookings can be returned");
        }

        String authorization = getAuthorizationHeader();

        // Make Vehicle Available
        vehicleClient.updateStatus(
                authorization,
                booking.getVehicleId(),
                "AVAILABLE");

        booking.setStatus(BookingStatus.RETURNED);

        if (booking.getTripStatus() == TripStatus.STARTED) {
            booking.setTripStatus(TripStatus.COMPLETED);
        }

        Booking updatedBooking = repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    // Assign Driver Separately
    @Override
    @Transactional
    public BookingResponse assignDriver(Long bookingId, Long driverId) {

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + bookingId));

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new IllegalArgumentException(
                    "Driver can only be assigned to a reserved booking");
        }

        if (booking.getTripStatus() != TripStatus.NOT_ASSIGNED) {
            throw new IllegalArgumentException(
                    "A driver is already assigned or the trip has started");
        }

        String authorization = getAuthorizationHeader();

        // Check whether the user exists
        UserResponse driver = userClient.getUserById(
                authorization,
                driverId);

        if (driver == null) {
            throw new IllegalArgumentException("Driver not found");
        }

        // Assign Driver
        booking.setDriverId(driver.getId());
        booking.setTripStatus(TripStatus.ASSIGNED);

        Booking updatedBooking = repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    // Start Trip
    @Override
    @Transactional
    public BookingResponse startTrip(Long bookingId) {

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + bookingId));

        if (booking.getDriverId() == null ||
                booking.getTripStatus() != TripStatus.ASSIGNED) {

            throw new IllegalArgumentException(
                    "A driver must be assigned before starting the trip");
        }

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new IllegalArgumentException(
                    "Only reserved bookings can start a trip");
        }

        booking.setTripStatus(TripStatus.STARTED);

        Booking updatedBooking = repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    // Complete Trip
    @Override
    @Transactional
    public BookingResponse completeTrip(Long bookingId) {

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + bookingId));

        if (booking.getTripStatus() != TripStatus.STARTED) {
            throw new IllegalArgumentException(
                    "Only started trips can be completed");
        }

        booking.setTripStatus(TripStatus.COMPLETED);

        Booking updatedBooking = repository.save(booking);

        return mapToResponse(updatedBooking);
    }

    // Validate Booking Details
    private void validateBooking(BookingRequest request) {

        if (request.getStartDate() == null ||
                request.getEndDate() == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (!request.getEndDate().isAfter(
                request.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date must be after start date");
        }

        if (request.getVehicleId() == null) {
            throw new IllegalArgumentException(
                    "Vehicle ID is required");
        }

        if (request.getDistanceKm() == null ||
                request.getDistanceKm() <= 0) {

            throw new IllegalArgumentException(
                    "Distance must be greater than zero");
        }

        if (request.getNumberOfPassengers() == null ||
                request.getNumberOfPassengers() <= 0) {

            throw new IllegalArgumentException(
                    "Number of passengers must be greater than zero");
        }
    }

    // Convert Booking Entity To Response
    private BookingResponse mapToResponse(Booking booking) {

        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .vehicleId(booking.getVehicleId())
                .driverId(booking.getDriverId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .source(booking.getSource())
                .destination(booking.getDestination())
                .tripCost(booking.getTripCost())
                .numberOfPassengers(
                        booking.getNumberOfPassengers())
                .status(booking.getStatus())
                .tripStatus(booking.getTripStatus())
                .build();
    }

    // Get Authorization Header
    private String getAuthorizationHeader() {

        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            throw new IllegalStateException(
                    "No active HTTP request found");
        }

        String authorization = attributes.getRequest()
                .getHeader("Authorization");

        if (authorization == null ||
                authorization.isBlank()) {

            throw new IllegalStateException(
                    "Authorization header is missing");
        }

        return authorization;
    }
}