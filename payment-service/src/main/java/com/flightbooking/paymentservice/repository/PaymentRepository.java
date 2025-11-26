package com.flightbooking.paymentservice.repository;

import com.flightbooking.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByPaymentReference(String paymentReference);
    List<Payment> findByBookingId(Long bookingId);
    List<Payment> findByUserId(Long userId);
    Optional<Payment> findByBookingReference(String bookingReference);
}
