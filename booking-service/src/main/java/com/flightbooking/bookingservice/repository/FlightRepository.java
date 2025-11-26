package com.flightbooking.bookingservice.repository;

import com.flightbooking.bookingservice.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
    
    @Query("SELECT f FROM Flight f WHERE f.departureAirport = :departure " +
           "AND f.arrivalAirport = :arrival " +
           "AND DATE(f.departureTime) = DATE(:departureDate) " +
           "AND f.availableSeats >= :passengers")
    List<Flight> searchFlights(@Param("departure") String departureAirport,
                              @Param("arrival") String arrivalAirport,
                              @Param("departureDate") LocalDateTime departureDate,
                              @Param("passengers") Integer passengers);
    
    List<Flight> findByDepartureAirportAndArrivalAirport(String departureAirport, String arrivalAirport);
    
    @Query("SELECT f FROM Flight f WHERE f.availableSeats > 0")
    List<Flight> findAvailableFlights();
}
