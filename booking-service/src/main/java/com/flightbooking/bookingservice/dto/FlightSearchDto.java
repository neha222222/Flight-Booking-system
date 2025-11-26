package com.flightbooking.bookingservice.dto;

import java.time.LocalDateTime;

public class FlightSearchDto {
    private String departureAirport;
    private String arrivalAirport;
    private LocalDateTime departureDate;
    private Integer passengers;
    
    // Constructors
    public FlightSearchDto() {}
    
    public FlightSearchDto(String departureAirport, String arrivalAirport, 
                          LocalDateTime departureDate, Integer passengers) {
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.departureDate = departureDate;
        this.passengers = passengers;
    }
    
    // Getters and Setters
    public String getDepartureAirport() { return departureAirport; }
    public void setDepartureAirport(String departureAirport) { this.departureAirport = departureAirport; }
    
    public String getArrivalAirport() { return arrivalAirport; }
    public void setArrivalAirport(String arrivalAirport) { this.arrivalAirport = arrivalAirport; }
    
    public LocalDateTime getDepartureDate() { return departureDate; }
    public void setDepartureDate(LocalDateTime departureDate) { this.departureDate = departureDate; }
    
    public Integer getPassengers() { return passengers; }
    public void setPassengers(Integer passengers) { this.passengers = passengers; }
}
