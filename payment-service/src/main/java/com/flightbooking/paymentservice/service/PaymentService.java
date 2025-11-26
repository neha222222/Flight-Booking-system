package com.flightbooking.paymentservice.service;

import com.flightbooking.paymentservice.dto.PaymentRequestDto;
import com.flightbooking.paymentservice.entity.Payment;
import com.flightbooking.paymentservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private RestTemplate restTemplate;

    public Payment processPayment(PaymentRequestDto paymentRequest, Long userId) {
        String paymentReference = "PAY" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        Payment payment = new Payment(
            paymentReference,
            paymentRequest.getBookingId(),
            paymentRequest.getBookingReference(),
            userId,
            paymentRequest.getAmount(),
            paymentRequest.getPaymentMethod()
        );

        payment = paymentRepository.save(payment);

        // Simulate payment processing
        try {
            payment.setStatus(Payment.PaymentStatus.PROCESSING);
            paymentRepository.save(payment);

            // Mock payment gateway call
            boolean paymentSuccess = mockPaymentGateway(paymentRequest);

            if (paymentSuccess) {
                payment.setStatus(Payment.PaymentStatus.COMPLETED);
                payment.setTransactionId("TXN" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
                payment.setProcessedAt(LocalDateTime.now());
                
                // Update booking status via API call
                updateBookingStatus(payment.getBookingId(), "CONFIRMED");
                
                sendPaymentEvent(payment, "PAYMENT_COMPLETED");
            } else {
                payment.setStatus(Payment.PaymentStatus.FAILED);
                updateBookingStatus(payment.getBookingId(), "FAILED");
                sendPaymentEvent(payment, "PAYMENT_FAILED");
            }

            paymentRepository.save(payment);
            return payment;

        } catch (Exception e) {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            paymentRepository.save(payment);
            updateBookingStatus(payment.getBookingId(), "FAILED");
            sendPaymentEvent(payment, "PAYMENT_FAILED");
            throw new RuntimeException("Payment processing failed: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "booking-events")
    public void handleBookingEvent(Object bookingEvent) {
        // Handle booking events if needed
        System.out.println("Received booking event: " + bookingEvent.toString());
    }

    public List<Payment> getUserPayments(Long userId) {
        return paymentRepository.findByUserId(userId);
    }

    public Optional<Payment> getPaymentByReference(String paymentReference) {
        return paymentRepository.findByPaymentReference(paymentReference);
    }

    private boolean mockPaymentGateway(PaymentRequestDto paymentRequest) {
        // Mock payment gateway - simulate 90% success rate
        return Math.random() > 0.1;
    }

    private void updateBookingStatus(Long bookingId, String status) {
        try {
            String bookingServiceUrl = "http://localhost:8082/api/bookings/" + bookingId + "/status?status=" + status;
            restTemplate.put(bookingServiceUrl, null);
        } catch (Exception e) {
            System.err.println("Failed to update booking status: " + e.getMessage());
        }
    }

    private void sendPaymentEvent(Payment payment, String eventType) {
        PaymentEvent event = new PaymentEvent(
            payment.getId(),
            payment.getPaymentReference(),
            payment.getBookingId(),
            payment.getBookingReference(),
            payment.getUserId(),
            payment.getAmount(),
            payment.getStatus().toString(),
            eventType
        );
        
        kafkaTemplate.send("payment-events", event);
    }

    // Inner class for Kafka events
    public static class PaymentEvent {
        private Long paymentId;
        private String paymentReference;
        private Long bookingId;
        private String bookingReference;
        private Long userId;
        private Double amount;
        private String status;
        private String eventType;

        public PaymentEvent(Long paymentId, String paymentReference, Long bookingId,
                           String bookingReference, Long userId, Double amount, 
                           String status, String eventType) {
            this.paymentId = paymentId;
            this.paymentReference = paymentReference;
            this.bookingId = bookingId;
            this.bookingReference = bookingReference;
            this.userId = userId;
            this.amount = amount;
            this.status = status;
            this.eventType = eventType;
        }

        // Getters
        public Long getPaymentId() { return paymentId; }
        public String getPaymentReference() { return paymentReference; }
        public Long getBookingId() { return bookingId; }
        public String getBookingReference() { return bookingReference; }
        public Long getUserId() { return userId; }
        public Double getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getEventType() { return eventType; }
    }
}
