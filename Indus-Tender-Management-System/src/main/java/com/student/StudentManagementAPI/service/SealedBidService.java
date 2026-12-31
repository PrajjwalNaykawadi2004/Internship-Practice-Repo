package com.student.StudentManagementAPI.service;

import com.student.StudentManagementAPI.entity.SealedBid;
import com.student.StudentManagementAPI.repository.SealedBidRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.util.concurrent.TimeUnit;
import com.student.StudentManagementAPI.dto.BidRankingResponse;
import com.student.StudentManagementAPI.entity.Tender;
import com.student.StudentManagementAPI.repository.TenderRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import org.springframework.beans.factory.annotation.Qualifier;
import java.security.PublicKey;
import java.security.PrivateKey;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SealedBidService {

    private final SealedBidRepository sealedBidRepository;
    private final AesEncryptionService aesEncryptionService;
    private final HybridEncryptionService hybridEncryptionService;
    private final StringRedisTemplate redisTemplate;
    private final TenderRepository tenderRepository;
    private final PublicKey committeePublicKey;
    private final PrivateKey committeePrivateKey;

    public SealedBidService(
            SealedBidRepository sealedBidRepository,
            AesEncryptionService aesEncryptionService,
            HybridEncryptionService hybridEncryptionService,
            StringRedisTemplate redisTemplate,
            TenderRepository tenderRepository,
            @Qualifier("committeePublicKey") PublicKey committeePublicKey,
            @Qualifier("committeePrivateKey") PrivateKey committeePrivateKey) {

        this.sealedBidRepository = sealedBidRepository;
        this.aesEncryptionService = aesEncryptionService;
        this.hybridEncryptionService = hybridEncryptionService;
        this.redisTemplate = redisTemplate;
        this.tenderRepository = tenderRepository;
        this.committeePublicKey = committeePublicKey;
        this.committeePrivateKey = committeePrivateKey;
    }

    public SealedBid submitBid(SealedBid bid, String amount) throws Exception {

        Long vendorId = bid.getVendor().getVendorId();
        Long tenderId = bid.getTender().getTenderId();

        // Step 0: Validate tender status and closing time
        if (bid.getTender().getStatus() == null
                || !bid.getTender().getStatus().equalsIgnoreCase("OPEN")
                || bid.getTender().getClosingTime() == null
                || !LocalDateTime.now().isBefore(
                bid.getTender().getClosingTime())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tender is closed. Bid submission is not allowed."
            );
        }

        // Step 1: Check duplicate bid first
        boolean alreadySubmitted =
                sealedBidRepository.existsByVendorVendorIdAndTenderTenderId(
                        vendorId, tenderId);

        if (alreadySubmitted) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vendor has already submitted a bid for this tender"
            );
        }

        // Step 2: Check rate limit
        String redisKey = "bid:attempts:" + vendorId;

        String attempts = redisTemplate.opsForValue().get(redisKey);

        if (attempts != null && Integer.parseInt(attempts) >= 3) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Bid submission limit reached. Try again after 15 minutes."
            );
        }

        Long count = redisTemplate.opsForValue().increment(redisKey);

        if (count != null && count == 1) {
            redisTemplate.expire(redisKey, 15, TimeUnit.MINUTES);
        }

        // Step 3: Hybrid Encryption
        HybridEncryptionService.EncryptedBid encryptedBid =
                hybridEncryptionService.encryptBid(
                        amount, committeePublicKey);

        bid.setEncryptedBidAmount(
                encryptedBid.getEncryptedAmount());

        bid.setWrappedAesKey(
                encryptedBid.getWrappedAesKey());

        bid.setSubmissionTime(LocalDateTime.now());

        // Step 4: Save bid
        return sealedBidRepository.save(bid);
    }

    public List<BidRankingResponse> getTopThreeBidRankings(
            Long tenderId) throws Exception {

        // Step 1: Find tender
        Tender tender = tenderRepository.findById(tenderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tender not found"
                ));

        // Step 2: Allow ranking only after tender closes
        if (tender.getStatus() == null
                || !tender.getStatus().equalsIgnoreCase("CLOSED")
                || tender.getClosingTime() == null
                || LocalDateTime.now().isBefore(tender.getClosingTime())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bid ranking is available only after tender closure"
            );
        }

        // Step 3: Fetch all bids
        List<SealedBid> bids =
                sealedBidRepository.findByTenderTenderId(tenderId);

        // Step 4: Decrypt bid amounts
        java.util.Map<Long, BigDecimal> amounts =
                new java.util.HashMap<>();

        for (SealedBid bid : bids) {

            String decryptedAmount;

            if (bid.getWrappedAesKey() != null
                    && !bid.getWrappedAesKey().isBlank()) {

                decryptedAmount = hybridEncryptionService.decryptBid(
                        bid.getEncryptedBidAmount(),
                        bid.getWrappedAesKey(),
                        committeePrivateKey
                );

            } else {

                decryptedAmount = aesEncryptionService.decrypt(
                        bid.getEncryptedBidAmount()
                );
            }

            amounts.put(
                    bid.getBidId(),
                    new BigDecimal(decryptedAmount)
            );
        }

        // Step 5: Sort lowest amount first
        bids.sort(
                Comparator
                        .comparing((SealedBid bid) ->
                                amounts.get(bid.getBidId()))
                        .thenComparing(
                                SealedBid::getSubmissionTime,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(SealedBid::getBidId)
        );

        // Step 6: Prepare L1, L2 and L3
        List<BidRankingResponse> rankings = new ArrayList<>();

        String[] rankNames = {"L1", "L2", "L3"};

        for (int i = 0; i < Math.min(3, bids.size()); i++) {

            SealedBid bid = bids.get(i);

            rankings.add(new BidRankingResponse(
                    rankNames[i],
                    bid.getBidId(),
                    bid.getVendor().getCompanyName(),
                    amounts.get(bid.getBidId()),
                    bid.getSubmissionTime()
            ));
        }

        return rankings;
    }
}
