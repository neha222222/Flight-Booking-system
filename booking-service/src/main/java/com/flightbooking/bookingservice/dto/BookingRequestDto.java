package com.flightbooking.bookingservice.dto;

public class BookingRequestDto {
    private Long flightId;
    private String passengerName;
    private String passengerEmail;
    private String passengerPhone;
    private String seatNumber;
    
    // Constructors
    public BookingRequestDto() {}
    
    public BookingRequestDto(Long flightId, String passengerName, String passengerEmail,
                           String passengerPhone, String seatNumber) {
        this.flightId = flightId;
        this.passengerName = passengerName;
        this.passengerEmail = passengerEmail;
        this.passengerPhone = passengerPhone;
        this.seatNumber = seatNumber;
    }
    
    // Getters and Setters
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }
    
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    
    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }
    
    public String getPassengerPhone() { return passengerPhone; }
    public void setPassengerPhone(String passengerPhone) { this.passengerPhone = passengerPhone; }
    
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
}
