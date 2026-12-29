package com.student.StudentManagementAPI.controller;

import com.student.StudentManagementAPI.entity.SealedBid;
import com.student.StudentManagementAPI.entity.Tender;
import com.student.StudentManagementAPI.entity.User;
import com.student.StudentManagementAPI.entity.Vendor;
import com.student.StudentManagementAPI.repository.TenderRepository;
import com.student.StudentManagementAPI.repository.UserRepository;
import com.student.StudentManagementAPI.repository.VendorRepository;
import com.student.StudentManagementAPI.service.SealedBidService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.student.StudentManagementAPI.dto.BidRankingResponse;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/bids")
public class SealedBidController {

    private final SealedBidService sealedBidService;
    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final TenderRepository tenderRepository;

    public SealedBidController(
            SealedBidService sealedBidService,
            UserRepository userRepository,
            VendorRepository vendorRepository,
            TenderRepository tenderRepository) {

        this.sealedBidService = sealedBidService;
        this.userRepository = userRepository;
        this.vendorRepository = vendorRepository;
        this.tenderRepository = tenderRepository;
    }

    @PostMapping
    public SealedBid submitBid(
            @RequestBody BidRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) throws Exception {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        User user = userRepository.findByUsername(
                authentication.getName());

        if (user == null || user.getEmail() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Vendor account not found");
        }

        Vendor vendor = vendorRepository.findByEmail(user.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No vendor profile is linked to this account"));

        if (request.getTenderId() == null || request.getAmount() == null
                || request.getAmount().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tender ID and bid amount are required");
        }

        Tender tender = tenderRepository.findById(request.getTenderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tender not found"));

        SealedBid bid = new SealedBid();
        bid.setVendor(vendor);
        bid.setTender(tender);

        SealedBid savedBid =
                sealedBidService.submitBid(bid, request.getAmount());

        httpRequest.setAttribute(
                "auditEntityId", savedBid.getBidId());

        return savedBid;
    }

    @GetMapping("/ranking/{tenderId}")
    public List<BidRankingResponse> getBidRankings(
            @PathVariable Long tenderId) throws Exception {

        return sealedBidService.getTopThreeBidRankings(tenderId);
    }

    public static class BidRequest {

        private Long tenderId;
        private String amount;

        public Long getTenderId() {
            return tenderId;
        }

        public void setTenderId(Long tenderId) {
            this.tenderId = tenderId;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }
    }
}