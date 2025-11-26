package com.flightbooking.bookingservice.controller;

import com.flightbooking.bookingservice.dto.BookingRequestDto;
import com.flightbooking.bookingservice.dto.FlightSearchDto;
import com.flightbooking.bookingservice.dto.SeatReservationRequestDto;
import com.flightbooking.bookingservice.entity.Booking;
import com.flightbooking.bookingservice.entity.Flight;
import com.flightbooking.bookingservice.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/search-flights")
    public ResponseEntity<List<Flight>> searchFlights(@RequestBody FlightSearchDto searchDto) {
        try {
            List<Flight> flights = bookingService.searchFlights(searchDto);
            return ResponseEntity.ok(flights);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/book")
    public ResponseEntity<?> createBooking(@RequestBody BookingRequestDto bookingRequest,
                                         @RequestHeader("User-Id") Long userId) {
        try {
            Booking booking = bookingService.createBooking(bookingRequest, userId);
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getUserBookings(@PathVariable Long userId) {
        List<Booking> bookings = bookingService.getUserBookings(userId);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/reference/{bookingReference}")
    public ResponseEntity<Booking> getBookingByReference(@PathVariable String bookingReference) {
        Optional<Booking> booking = bookingService.getBookingByReference(bookingReference);
        return booking.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{bookingId}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long bookingId,
                                                @RequestParam String status) {
        try {
            Booking.BookingStatus bookingStatus = Booking.BookingStatus.valueOf(status.toUpperCase());
            bookingService.updateBookingStatus(bookingId, bookingStatus);
            return ResponseEntity.ok("Booking status updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid status or booking not found");
        }
    }

    @PostMapping("/reserve-seat")
    public ResponseEntity<?> reserveSeat(@RequestBody SeatReservationRequestDto reservationRequest,
                                       @RequestHeader("User-Id") Long userId) {
                                        System.out.println("reserving seat: " + reservationRequest.getFlightId() + ", seat: " + reservationRequest.getSeatNumber() + ", userId: " + userId);
        try {
            boolean reserved = bookingService.reserveSeat(reservationRequest.getFlightId(), reservationRequest.getSeatNumber(), userId);
            if (reserved) {
                return ResponseEntity.ok("Seat reserved successfully for 15 minutes");
            } else {
                return ResponseEntity.badRequest().body("Seat is already reserved or taken");
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/release-seat")
    public ResponseEntity<?> releaseSeat(@RequestParam Long flightId,
                                       @RequestParam String seatNumber,
                                       @RequestHeader("User-Id") Long userId) {
        try {
            boolean released = bookingService.releaseSeatReservation(flightId, seatNumber, userId);
            if (released) {
                return ResponseEntity.ok("Seat reservation released");
            } else {
                return ResponseEntity.badRequest().body("No reservation found or not authorized");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/available-seats/{flightId}")
    public ResponseEntity<java.util.Set<String>> getAvailableSeats(@PathVariable Long flightId) {
        try {
            java.util.Set<String> availableSeats = bookingService.getAvailableSeats(flightId);
            return ResponseEntity.ok(availableSeats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/book-with-reservation")
    public ResponseEntity<?> createBookingWithReservation(@RequestBody BookingRequestDto bookingRequest,
                                                         @RequestHeader("User-Id") Long userId) {
        try {
            Booking booking = bookingService.createBookingWithReservation(bookingRequest, userId);
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/extend-reservation")
    public ResponseEntity<?> extendSeatReservation(@RequestParam Long flightId,
                                                  @RequestParam String seatNumber,
                                                  @RequestHeader("User-Id") Long userId) {
        try {
            boolean extended = bookingService.extendSeatReservation(flightId, seatNumber, userId);
            if (extended) {
                return ResponseEntity.ok("Seat reservation extended by 10 minutes");
            } else {
                return ResponseEntity.badRequest().body("No reservation found or not authorized");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
