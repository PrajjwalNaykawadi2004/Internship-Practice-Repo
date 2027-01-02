package com.student.StudentManagementAPI.controller;

import com.student.StudentManagementAPI.entity.EmdPayment;
import com.student.StudentManagementAPI.entity.User;
import com.student.StudentManagementAPI.entity.Vendor;
import com.student.StudentManagementAPI.repository.UserRepository;
import com.student.StudentManagementAPI.repository.VendorRepository;
import com.student.StudentManagementAPI.service.EmdPaymentService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/emd-payments")
public class EmdPaymentController {

    private final EmdPaymentService emdPaymentService;
    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;

    public EmdPaymentController(
            EmdPaymentService emdPaymentService,
            UserRepository userRepository,
            VendorRepository vendorRepository) {

        this.emdPaymentService = emdPaymentService;
        this.userRepository = userRepository;
        this.vendorRepository = vendorRepository;
    }

    @PostMapping
    public EmdPaymentResponse createPayment(
            @RequestBody EmdPaymentRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        User user = userRepository.findByUsername(
                authentication.getName());

        if (user == null || user.getEmail() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vendor account not found");
        }

        Vendor vendor = vendorRepository.findByEmail(user.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Vendor profile not found"));

        if (request.getTenderId() == null || request.getAmount() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tender ID and amount are required");
        }

        EmdPayment payment = emdPaymentService.createPayment(
                vendor,
                request.getTenderId(),
                request.getAmount(),
                idempotencyKey);

        return new EmdPaymentResponse(
                payment.getPaymentId(),
                payment.getTender().getTenderId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }

    public static class EmdPaymentRequest {

        private Long tenderId;
        private BigDecimal amount;

        public Long getTenderId() {
            return tenderId;
        }

        public void setTenderId(Long tenderId) {
            this.tenderId = tenderId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    public static class EmdPaymentResponse {

        private Long paymentId;
        private Long tenderId;
        private BigDecimal amount;
        private String status;
        private LocalDateTime createdAt;

        public EmdPaymentResponse(
                Long paymentId,
                Long tenderId,
                BigDecimal amount,
                String status,
                LocalDateTime createdAt) {

            this.paymentId = paymentId;
            this.tenderId = tenderId;
            this.amount = amount;
            this.status = status;
            this.createdAt = createdAt;
        }

        public Long getPaymentId() {
            return paymentId;
        }

        public Long getTenderId() {
            return tenderId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public String getStatus() {
            return status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }
}
