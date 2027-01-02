package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.EmdPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmdPaymentRepository
        extends JpaRepository<EmdPayment, Long> {

    Optional<EmdPayment> findByIdempotencyKey(String idempotencyKey);

    boolean existsByVendorVendorIdAndTenderTenderId(
            Long vendorId,
            Long tenderId
    );
}