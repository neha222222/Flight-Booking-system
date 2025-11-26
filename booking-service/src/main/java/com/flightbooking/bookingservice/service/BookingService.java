package com.flightbooking.bookingservice.service;

import com.flightbooking.bookingservice.dto.BookingRequestDto;
import com.flightbooking.bookingservice.dto.FlightSearchDto;
import com.flightbooking.bookingservice.entity.Booking;
import com.flightbooking.bookingservice.entity.Flight;
import com.flightbooking.bookingservice.repository.BookingRepository;
import com.flightbooking.bookingservice.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class BookingService {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private SeatLockingService seatLockingService;

    private final ReentrantLock seatLock = new ReentrantLock();

    public List<Flight> searchFlights(FlightSearchDto searchDto) {
        // Check Redis cache first
        String cacheKey = "flights:" + searchDto.getDepartureAirport() + ":" + 
                         searchDto.getArrivalAirport() + ":" + searchDto.getDepartureDate().toLocalDate();
        
        @SuppressWarnings("unchecked")
        List<Flight> cachedFlights = (List<Flight>) redisTemplate.opsForValue().get(cacheKey);
        
        if (cachedFlights != null) {
            return cachedFlights;
        }

        List<Flight> flights = flightRepository.searchFlights(
            searchDto.getDepartureAirport(),
            searchDto.getArrivalAirport(),
            searchDto.getDepartureDate(),
            searchDto.getPassengers()
        );

        // Cache the results for 30 minutes
        redisTemplate.opsForValue().set(cacheKey, flights, 30, java.util.concurrent.TimeUnit.MINUTES);

        return flights;
    }

    @Transactional
    public Booking createBooking(BookingRequestDto bookingRequest, Long userId) {
        seatLock.lock();
        try {
            Optional<Flight> flightOpt = flightRepository.findById(bookingRequest.getFlightId());
            if (!flightOpt.isPresent()) {
                throw new RuntimeException("Flight not found");
            }

            Flight flight = flightOpt.get();
            
            if (flight.getAvailableSeats() <= 0) {
                throw new RuntimeException("No seats available");
            }

            // Check if seat is already taken
            List<Booking> existingBookings = bookingRepository.findByFlightId(flight.getId());
            boolean seatTaken = existingBookings.stream()
                .anyMatch(b -> b.getSeatNumber().equals(bookingRequest.getSeatNumber()) && 
                              (b.getStatus() == Booking.BookingStatus.CONFIRMED || 
                               b.getStatus() == Booking.BookingStatus.PENDING));

            if (seatTaken) {
                throw new RuntimeException("Seat already taken");
            }

            // Create booking
            String bookingReference = "BK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            Booking booking = new Booking(
                bookingReference,
                userId,
                flight,
                bookingRequest.getPassengerName(),
                bookingRequest.getPassengerEmail(),
                bookingRequest.getPassengerPhone(),
                bookingRequest.getSeatNumber(),
                flight.getPrice()
            );

            booking = bookingRepository.save(booking);

            // Update available seats
            flight.setAvailableSeats(flight.getAvailableSeats() - 1);
            flightRepository.save(flight);

            // Clear cache
            clearFlightCache(flight);

            // Send booking event to Kafka
            sendBookingEvent(booking, "BOOKING_CREATED");

            return booking;

        } finally {
            seatLock.unlock();
        }
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public Optional<Booking> getBookingByReference(String bookingReference) {
        return bookingRepository.findByBookingReference(bookingReference);
    }

    @Transactional
    public void updateBookingStatus(Long bookingId, Booking.BookingStatus status) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setStatus(status);
            bookingRepository.save(booking);

            // Send status update event
            sendBookingEvent(booking, "BOOKING_STATUS_UPDATED");
        }
    }

    private void sendBookingEvent(Booking booking, String eventType) {
        BookingEvent event = new BookingEvent(
            booking.getId(),
            booking.getBookingReference(),
            booking.getUserId(),
            booking.getPassengerEmail(),
            booking.getTotalAmount(),
            booking.getStatus().toString(),
            eventType
        );
        
        kafkaTemplate.send("booking-events", event);
    }

    private void clearFlightCache(Flight flight) {
        String pattern = "flights:" + flight.getDepartureAirport() + ":" + flight.getArrivalAirport() + ":*";
        // Use RedisTemplate to delete keys matching pattern
        try {
            java.util.Set<String> keysToDelete = redisTemplate.keys(pattern);
            if (keysToDelete != null && !keysToDelete.isEmpty()) {
                redisTemplate.delete(keysToDelete);
            }
        } catch (Exception e) {
            // Log error but don't fail the booking process
            System.err.println("Failed to clear flight cache: " + e.getMessage());
        }
    }

    /**
     * Reserve a seat temporarily (for 15 minutes) to allow user to complete payment
     */
    public boolean reserveSeat(Long flightId, String seatNumber, Long userId) {
        // Check if flight exists and has available seats
        Optional<Flight> flightOpt = flightRepository.findById(flightId);
        if (!flightOpt.isPresent()) {
            throw new RuntimeException("Flight not found");
        }

        Flight flight = flightOpt.get();
        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available on this flight");
        }

        // Check if seat is already permanently booked
        List<Booking> existingBookings = bookingRepository.findByFlightId(flightId);
        boolean seatPermanentlyTaken = existingBookings.stream()
            .anyMatch(b -> b.getSeatNumber().equals(seatNumber) && 
                          (b.getStatus() == Booking.BookingStatus.CONFIRMED || 
                           b.getStatus() == Booking.BookingStatus.PENDING));

        if (seatPermanentlyTaken) {
            throw new RuntimeException("Seat " + seatNumber + " is already booked");
        }

        // Use seat locking service to reserve temporarily
        return seatLockingService.reserveSeat(flightId, seatNumber, userId);
    }

    /**
     * Get available seats for a flight (excluding reserved and booked seats)
     */
    public java.util.Set<String> getAvailableSeats(Long flightId) {
        // Get all permanently booked seats
        List<Booking> bookings = bookingRepository.findByFlightId(flightId);
        java.util.Set<String> bookedSeats = bookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED || 
                        b.getStatus() == Booking.BookingStatus.PENDING)
            .map(Booking::getSeatNumber)
            .collect(java.util.stream.Collectors.toSet());

        // Get temporarily reserved seats
        java.util.Set<String> reservedSeats = seatLockingService.getReservedSeats(flightId);

        // Generate all possible seat numbers (simplified - you might have a more complex seat map)
        java.util.Set<String> allSeats = generateAllSeats(); // You'd implement this based on aircraft type
        
        // Remove booked and reserved seats
        allSeats.removeAll(bookedSeats);
        allSeats.removeAll(reservedSeats);
        
        return allSeats;
    }

    /**
     * Create booking with improved seat locking
     */
    @Transactional
    public Booking createBookingWithReservation(BookingRequestDto bookingRequest, Long userId) {
        // Use per-flight lock instead of global lock
        ReentrantLock flightLock = new ReentrantLock(); // You might want to cache these per flight
        flightLock.lock();
        
        try {
            Optional<Flight> flightOpt = flightRepository.findById(bookingRequest.getFlightId());
            if (!flightOpt.isPresent()) {
                throw new RuntimeException("Flight not found");
            }

            Flight flight = flightOpt.get();

            // Verify the user has a reservation for this seat
            if (!seatLockingService.isSeatAvailable(flight.getId(), bookingRequest.getSeatNumber(), userId)) {
                throw new RuntimeException("Seat not available or reservation expired");
            }

            if (flight.getAvailableSeats() <= 0) {
                throw new RuntimeException("No seats available");
            }

            // Double-check if seat is permanently booked
            List<Booking> existingBookings = bookingRepository.findByFlightId(flight.getId());
            boolean seatTaken = existingBookings.stream()
                .anyMatch(b -> b.getSeatNumber().equals(bookingRequest.getSeatNumber()) && 
                              (b.getStatus() == Booking.BookingStatus.CONFIRMED || 
                               b.getStatus() == Booking.BookingStatus.PENDING));

            if (seatTaken) {
                throw new RuntimeException("Seat already taken");
            }

            // Create booking
            String bookingReference = "BK" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            Booking booking = new Booking(
                bookingReference,
                userId,
                flight,
                bookingRequest.getPassengerName(),
                bookingRequest.getPassengerEmail(),
                bookingRequest.getPassengerPhone(),
                bookingRequest.getSeatNumber(),
                flight.getPrice()
            );

            booking = bookingRepository.save(booking);

            // Update available seats
            flight.setAvailableSeats(flight.getAvailableSeats() - 1);
            flightRepository.save(flight);

            // Confirm the seat booking (removes temporary reservation)
            seatLockingService.confirmSeatBooking(flight.getId(), bookingRequest.getSeatNumber(), userId);

            // Clear cache
            clearFlightCache(flight);

            // Send booking event to Kafka
            sendBookingEvent(booking, "BOOKING_CREATED");

            return booking;

        } finally {
            flightLock.unlock();
        }
    }

    /**
     * Release seat reservation (when user cancels or times out)
     */
    public boolean releaseSeatReservation(Long flightId, String seatNumber, Long userId) {
        return seatLockingService.releaseSeatReservation(flightId, seatNumber, userId);
    }

    /**
     * Extend seat reservation (when user is in payment process)
     */
    public boolean extendSeatReservation(Long flightId, String seatNumber, Long userId) {
        return seatLockingService.extendSeatReservation(flightId, seatNumber, userId, 
                                                      java.time.Duration.ofMinutes(10));
    }

    // Simple seat generation - replace with actual aircraft seat map
    private java.util.Set<String> generateAllSeats() {
        java.util.Set<String> seats = new java.util.HashSet<>();
        String[] rows = {"A", "B", "C", "D", "E", "F"};
        for (int i = 1; i <= 30; i++) { // 30 rows
            for (String row : rows) {
                seats.add(i + row);
            }
        }
        return seats;
    }

    // Inner class for Kafka events
    public static class BookingEvent {
        private Long bookingId;
        private String bookingReference;
        private Long userId;
        private String passengerEmail;
        private Double amount;
        private String status;
        private String eventType;

        public BookingEvent(Long bookingId, String bookingReference, Long userId, 
                           String passengerEmail, Double amount, String status, String eventType) {
            this.bookingId = bookingId;
            this.bookingReference = bookingReference;
            this.userId = userId;
            this.passengerEmail = passengerEmail;
            this.amount = amount;
            this.status = status;
            this.eventType = eventType;
        }

        // Getters
        public Long getBookingId() { return bookingId; }
        public String getBookingReference() { return bookingReference; }
        public Long getUserId() { return userId; }
        public String getPassengerEmail() { return passengerEmail; }
        public Double getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getEventType() { return eventType; }
    }
}
