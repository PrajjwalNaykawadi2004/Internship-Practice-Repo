package com.student.StudentManagementAPI.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "sealed_bids",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"vendor_id", "tender_id"}
                )
        }
)
public class SealedBid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bidId;

    @ManyToOne
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @ManyToOne
    @JoinColumn(name = "tender_id", nullable = false)
    private Tender tender;

    @Column(nullable = false, length = 2000)
    private String encryptedBidAmount;

    @Column(length = 1024)
    private String wrappedAesKey;

    private LocalDateTime submissionTime;

    public Long getBidId() {
        return bidId;
    }

    public void setBidId(Long bidId) {
        this.bidId = bidId;
    }

    public Vendor getVendor() {
        return vendor;
    }

    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }

    public Tender getTender() {
        return tender;
    }

    public void setTender(Tender tender) {
        this.tender = tender;
    }

    public String getEncryptedBidAmount() {
        return encryptedBidAmount;
    }

    public void setEncryptedBidAmount(String encryptedBidAmount) {
        this.encryptedBidAmount = encryptedBidAmount;
    }

    public String getWrappedAesKey() {
        return wrappedAesKey;
    }

    public void setWrappedAesKey(String wrappedAesKey) {
        this.wrappedAesKey = wrappedAesKey;
    }

    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(LocalDateTime submissionTime) {
        this.submissionTime = submissionTime;
    }
}