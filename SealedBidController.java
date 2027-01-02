package com.student.StudentManagementAPI.controller;

import com.student.StudentManagementAPI.entity.SealedBid;
import com.student.StudentManagementAPI.service.SealedBidService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bids")
public class SealedBidController {

    private final SealedBidService sealedBidService;

    public SealedBidController(SealedBidService sealedBidService) {
        this.sealedBidService = sealedBidService;
    }

    @PostMapping
    public SealedBid submitBid(
            @RequestBody BidRequest request) throws Exception {

        SealedBid bid = new SealedBid();
        bid.setVendor(request.getVendor());
        bid.setTender(request.getTender());

        return sealedBidService.submitBid(bid, request.getAmount());
    }

    @GetMapping
    public List<SealedBid> getAllBids() {
        return sealedBidService.getAllBids();
    }

    public static class BidRequest {

        private com.student.StudentManagementAPI.entity.Vendor vendor;
        private com.student.StudentManagementAPI.entity.Tender tender;
        private String amount;

        public com.student.StudentManagementAPI.entity.Vendor getVendor() {
            return vendor;
        }

        public void setVendor(
                com.student.StudentManagementAPI.entity.Vendor vendor) {
            this.vendor = vendor;
        }

        public com.student.StudentManagementAPI.entity.Tender getTender() {
            return tender;
        }

        public void setTender(
                com.student.StudentManagementAPI.entity.Tender tender) {
            this.tender = tender;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }
    }
}