package com.flightbooking.notificationservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private JavaMailSender mailSender;

    @KafkaListener(topics = "booking-events")
    public void handleBookingEvent(Object bookingEvent) {
        try {
            System.out.println("Received booking event: " + bookingEvent.toString());
            
            // Parse booking event and send notification
            // In a real implementation, you'd deserialize the JSON properly
            sendBookingNotification("user@example.com", "Booking Confirmation", 
                                  "Your booking has been confirmed!");
            
        } catch (Exception e) {
            System.err.println("Error processing booking event: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "payment-events")
    public void handlePaymentEvent(Object paymentEvent) {
        try {
            System.out.println("Received payment event: " + paymentEvent.toString());
            
            // Parse payment event and send notification
            sendPaymentNotification("user@example.com", "Payment Confirmation", 
                                   "Your payment has been processed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error processing payment event: " + e.getMessage());
        }
    }

    public void sendBookingNotification(String to, String subject, String message) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(to);
            mailMessage.setSubject(subject);
            mailMessage.setText(message);
            mailMessage.setFrom("noreply@flightbooking.com");
            
            // Mock email sending - in real implementation, uncomment below
            // mailSender.send(mailMessage);
            
            System.out.println("Email sent to: " + to + " with subject: " + subject);
            
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendPaymentNotification(String to, String subject, String message) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(to);
            mailMessage.setSubject(subject);
            mailMessage.setText(message);
            mailMessage.setFrom("payments@flightbooking.com");
            
            // Mock email sending - in real implementation, uncomment below
            // mailSender.send(mailMessage);
            
            System.out.println("Payment email sent to: " + to + " with subject: " + subject);
            
        } catch (Exception e) {
            System.err.println("Failed to send payment email: " + e.getMessage());
        }
    }

    public void sendSMS(String phoneNumber, String message) {
        // Mock SMS sending - integrate with Twilio or other SMS provider
        System.out.println("SMS sent to: " + phoneNumber + " with message: " + message);
    }
}
