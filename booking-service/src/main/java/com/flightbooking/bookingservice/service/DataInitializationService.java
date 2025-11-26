package com.flightbooking.bookingservice.service;

import com.flightbooking.bookingservice.entity.Flight;
import com.flightbooking.bookingservice.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializationService implements CommandLineRunner {

    @Autowired
    private FlightRepository flightRepository;

    @Override
    public void run(String... args) throws Exception {
        if (flightRepository.count() == 0) {
            initializeFlights();
        }
    }

    private void initializeFlights() {
        // Create sample flights
        Flight flight1 = new Flight(
            "AA101",
            "American Airlines",
            "JFK",
            "LAX",
            LocalDateTime.now().plusDays(1).withHour(8).withMinute(0),
            LocalDateTime.now().plusDays(1).withHour(11).withMinute(30),
            150,
            299.99
        );

        Flight flight2 = new Flight(
            "DL202",
            "Delta Airlines",
            "LAX",
            "JFK",
            LocalDateTime.now().plusDays(2).withHour(14).withMinute(0),
            LocalDateTime.now().plusDays(2).withHour(22).withMinute(30),
            180,
            349.99
        );

        Flight flight3 = new Flight(
            "UA303",
            "United Airlines",
            "ORD",
            "MIA",
            LocalDateTime.now().plusDays(3).withHour(10).withMinute(15),
            LocalDateTime.now().plusDays(3).withHour(13).withMinute(45),
            120,
            259.99
        );

        Flight flight4 = new Flight(
            "SW404",
            "Southwest Airlines",
            "DEN",
            "SEA",
            LocalDateTime.now().plusDays(4).withHour(16).withMinute(30),
            LocalDateTime.now().plusDays(4).withHour(18).withMinute(45),
            160,
            199.99
        );

        flightRepository.save(flight1);
        flightRepository.save(flight2);
        flightRepository.save(flight3);
        flightRepository.save(flight4);

        System.out.println("Sample flights initialized successfully!");
    }
}
