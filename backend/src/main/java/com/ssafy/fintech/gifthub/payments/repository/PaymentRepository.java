package com.ssafy.fintech.gifthub.payments.repository;

import com.ssafy.fintech.gifthub.payments.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}