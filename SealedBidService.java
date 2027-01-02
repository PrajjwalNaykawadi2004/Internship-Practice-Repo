package com.student.StudentManagementAPI.service;

import com.student.StudentManagementAPI.entity.SealedBid;
import com.student.StudentManagementAPI.repository.SealedBidRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SealedBidService {

    private final SealedBidRepository sealedBidRepository;
    private final AesEncryptionService aesEncryptionService;

    public SealedBidService(
            SealedBidRepository sealedBidRepository,
            AesEncryptionService aesEncryptionService) {
        this.sealedBidRepository = sealedBidRepository;
        this.aesEncryptionService = aesEncryptionService;
    }

    public SealedBid submitBid(SealedBid bid, String amount) throws Exception {

        Long vendorId = bid.getVendor().getVendorId();
        Long tenderId = bid.getTender().getTenderId();

        boolean alreadySubmitted =
                sealedBidRepository.existsByVendorVendorIdAndTenderTenderId(
                        vendorId, tenderId);

        if (alreadySubmitted) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vendor has already submitted a bid for this tender"
            );
        }

        bid.setEncryptedBidAmount(
                aesEncryptionService.encrypt(amount));

        bid.setSubmissionTime(LocalDateTime.now());

        return sealedBidRepository.save(bid);
    }

    public List<SealedBid> getAllBids() {
        return sealedBidRepository.findAll();
    }
}