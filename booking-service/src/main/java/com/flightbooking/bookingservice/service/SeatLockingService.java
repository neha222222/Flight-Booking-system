package com.flightbooking.bookingservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class SeatLockingService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // Per-flight locks to avoid global locking
    private final ConcurrentHashMap<Long, ReentrantLock> flightLocks = new ConcurrentHashMap<>();
    
    // Seat reservation timeout (15 minutes)
    private static final Duration SEAT_HOLD_TIMEOUT = Duration.ofMinutes(15);

    /**
     * Get or create a lock for a specific flight
     */
    private ReentrantLock getFlightLock(Long flightId) {
        return flightLocks.computeIfAbsent(flightId, k -> new ReentrantLock());
    }

    /**
     * Reserve a seat temporarily for a user
     * @param flightId Flight ID
     * @param seatNumber Seat number to reserve
     * @param userId User attempting to reserve
     * @return true if seat was successfully reserved
     */
    public boolean reserveSeat(Long flightId, String seatNumber, Long userId) {
        ReentrantLock flightLock = getFlightLock(flightId);
        flightLock.lock();
        
        try {
            String seatKey = getSeatReservationKey(flightId, seatNumber);
            
            // Check if seat is already reserved
            Object existingReservation = redisTemplate.opsForValue().get(seatKey);
            if (existingReservation != null) {
                // Check if it's reserved by the same user (allow re-reservation)
                if (existingReservation.equals(userId.toString())) {
                    // Extend the reservation
                    redisTemplate.opsForValue().set(seatKey, userId.toString(), SEAT_HOLD_TIMEOUT);
                    return true;
                }
                return false; // Seat already reserved by another user
            }
            
            // Reserve the seat
            redisTemplate.opsForValue().set(seatKey, userId.toString(), SEAT_HOLD_TIMEOUT);
            return true;
            
        } finally {
            flightLock.unlock();
        }
    }

    /**
     * Release a seat reservation
     */
    public boolean releaseSeatReservation(Long flightId, String seatNumber, Long userId) {
        ReentrantLock flightLock = getFlightLock(flightId);
        flightLock.lock();
        
        try {
            String seatKey = getSeatReservationKey(flightId, seatNumber);
            Object existingReservation = redisTemplate.opsForValue().get(seatKey);
            
            // Only allow the user who reserved it to release it
            if (existingReservation != null && existingReservation.equals(userId.toString())) {
                redisTemplate.delete(seatKey);
                return true;
            }
            return false;
            
        } finally {
            flightLock.unlock();
        }
    }

    /**
     * Check if a seat is available (not permanently booked and not temporarily reserved)
     */
    public boolean isSeatAvailable(Long flightId, String seatNumber, Long userId) {
        String seatKey = getSeatReservationKey(flightId, seatNumber);
        Object reservation = redisTemplate.opsForValue().get(seatKey);
        
        // Seat is available if:
        // 1. No reservation exists, OR
        // 2. Reservation exists but it's by the same user
        return reservation == null || reservation.equals(userId.toString());
    }

    /**
     * Confirm seat booking (remove from temporary reservation)
     */
    public void confirmSeatBooking(Long flightId, String seatNumber, Long userId) {
        releaseSeatReservation(flightId, seatNumber, userId);
    }

    /**
     * Get all reserved seats for a flight
     */
    public java.util.Set<String> getReservedSeats(Long flightId) {
        String pattern = "seat:reservation:" + flightId + ":*";
        java.util.Set<String> keys = redisTemplate.keys(pattern);
        
        return keys.stream()
            .map(key -> key.substring(key.lastIndexOf(':') + 1))
            .collect(java.util.stream.Collectors.toSet());
    }

    /**
     * Extend seat reservation (when user is in payment process)
     */
    public boolean extendSeatReservation(Long flightId, String seatNumber, Long userId, Duration extension) {
        ReentrantLock flightLock = getFlightLock(flightId);
        flightLock.lock();
        
        try {
            String seatKey = getSeatReservationKey(flightId, seatNumber);
            Object existingReservation = redisTemplate.opsForValue().get(seatKey);
            
            if (existingReservation != null && existingReservation.equals(userId.toString())) {
                redisTemplate.opsForValue().set(seatKey, userId.toString(), extension);
                return true;
            }
            return false;
            
        } finally {
            flightLock.unlock();
        }
    }

    /**
     * Generate Redis key for seat reservation
     */
    private String getSeatReservationKey(Long flightId, String seatNumber) {
        return "seat:reservation:" + flightId + ":" + seatNumber;
    }

    /**
     * Cleanup expired reservations (can be called by a scheduled task)
     */
    public void cleanupExpiredReservations() {
        // Redis TTL handles this automatically, but we can add manual cleanup if needed
        String pattern = "seat:reservation:*";
        java.util.Set<String> keys = redisTemplate.keys(pattern);
        
        if (keys != null) {
            for (String key : keys) {
                Long ttl = redisTemplate.getExpire(key);
                if (ttl != null && ttl <= 0) {
                    redisTemplate.delete(key);
                }
            }
        }
    }
}