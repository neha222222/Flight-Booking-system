package com.flightbooking.bookingservice.service;

import com.flightbooking.bookingservice.entity.Flight;
import com.flightbooking.bookingservice.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private FlightRepository flightRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize sample flight data
        if (flightRepository.count() == 0) {
            Flight flight1 = new Flight(
                "AA101",
                "American Airlines",
                "JFK",
                "LAX",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(6),
                180,
                299.99
            );

            Flight flight2 = new Flight(
                "UA202",
                "United Airlines",
                "LAX",
                "JFK",
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(2).plusHours(5),
                150,
                349.99
            );

            Flight flight3 = new Flight(
                "DL303",
                "Delta Airlines",
                "MIA",
                "NYC",
                LocalDateTime.now().plusDays(3),
                LocalDateTime.now().plusDays(3).plusHours(3),
                120,
                199.99
            );

            flightRepository.save(flight1);
            flightRepository.save(flight2);
            flightRepository.save(flight3);

            System.out.println("Sample flight data initialized");
        }
    }
}
