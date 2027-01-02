package com.student.StudentManagementAPI.service;

import com.student.StudentManagementAPI.entity.EmdPayment;
import com.student.StudentManagementAPI.entity.Tender;
import com.student.StudentManagementAPI.entity.Vendor;
import com.student.StudentManagementAPI.repository.EmdPaymentRepository;
import com.student.StudentManagementAPI.repository.TenderRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class EmdPaymentService {

    private final EmdPaymentRepository emdPaymentRepository;
    private final TenderRepository tenderRepository;
    private final StringRedisTemplate redisTemplate;

    public EmdPaymentService(
            EmdPaymentRepository emdPaymentRepository,
            TenderRepository tenderRepository,
            StringRedisTemplate redisTemplate) {

        this.emdPaymentRepository = emdPaymentRepository;
        this.tenderRepository = tenderRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public EmdPayment createPayment(
            Vendor vendor,
            Long tenderId,
            BigDecimal amount,
            String idempotencyKey) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "EMD amount must be greater than zero");
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid Idempotency-Key is required");
        }

        Long vendorId = vendor.getVendorId();

        // Check whether this request was already processed
        EmdPayment existing =
                emdPaymentRepository.findByIdempotencyKey(idempotencyKey)
                        .orElse(null);

        if (existing != null) {
            if (!existing.getVendor().getVendorId().equals(vendorId)
                    || !existing.getTender().getTenderId().equals(tenderId)
                    || existing.getAmount().compareTo(amount) != 0) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency-Key was already used for another request");
            }

            return existing;
        }

        // Claim the key atomically in Redis
        String redisKey = "emd:idempotency:" + idempotencyKey;

        String fingerprint =
                vendorId + ":" + tenderId + ":" + amount.stripTrailingZeros();

        Boolean claimed = redisTemplate.opsForValue().setIfAbsent(
                redisKey,
                fingerprint,
                24,
                java.util.concurrent.TimeUnit.HOURS
        );

        if (!Boolean.TRUE.equals(claimed)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment request is already being processed");
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        redisTemplate.delete(redisKey);
                    }
                }
        );

        // Prevent another EMD payment for the same vendor and tender
        if (emdPaymentRepository
                .existsByVendorVendorIdAndTenderTenderId(vendorId, tenderId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "EMD payment already exists for this tender");
        }

        Tender tender = tenderRepository.findById(tenderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tender not found"));

        EmdPayment payment = new EmdPayment();
        payment.setVendor(vendor);
        payment.setTender(tender);
        payment.setAmount(amount);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setStatus("INITIATED");
        payment.setCreatedAt(LocalDateTime.now());

        return emdPaymentRepository.save(payment);
    }
}