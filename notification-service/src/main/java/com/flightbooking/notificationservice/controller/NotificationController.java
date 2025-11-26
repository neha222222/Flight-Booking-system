package com.flightbooking.notificationservice.controller;

import com.flightbooking.notificationservice.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*", maxAge = 3600)
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/email")
    public ResponseEntity<?> sendEmail(@RequestParam String to,
                                     @RequestParam String subject,
                                     @RequestParam String message) {
        try {
            notificationService.sendBookingNotification(to, subject, message);
            return ResponseEntity.ok("Email sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send email: " + e.getMessage());
        }
    }

    @PostMapping("/sms")
    public ResponseEntity<?> sendSMS(@RequestParam String phoneNumber,
                                   @RequestParam String message) {
        try {
            notificationService.sendSMS(phoneNumber, message);
            return ResponseEntity.ok("SMS sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send SMS: " + e.getMessage());
        }
    }
}
