package com.flightbooking.paymentservice.controller;

import com.flightbooking.paymentservice.dto.PaymentRequestDto;
import com.flightbooking.paymentservice.entity.Payment;
import com.flightbooking.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@RequestBody PaymentRequestDto paymentRequest,
                                          @RequestHeader("User-Id") Long userId) {
        try {
            Payment payment = paymentService.processPayment(paymentRequest, userId);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Payment>> getUserPayments(@PathVariable Long userId) {
        List<Payment> payments = paymentService.getUserPayments(userId);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/reference/{paymentReference}")
    public ResponseEntity<Payment> getPaymentByReference(@PathVariable String paymentReference) {
        Optional<Payment> payment = paymentService.getPaymentByReference(paymentReference);
        return payment.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
