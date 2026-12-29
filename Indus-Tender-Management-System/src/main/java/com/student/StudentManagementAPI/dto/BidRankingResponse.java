package com.student.StudentManagementAPI.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BidRankingResponse {

    private String rank;
    private Long bidId;
    private String companyName;
    private BigDecimal bidAmount;
    private LocalDateTime submissionTime;

    public BidRankingResponse(
            String rank,
            Long bidId,
            String companyName,
            BigDecimal bidAmount,
            LocalDateTime submissionTime) {

        this.rank = rank;
        this.bidId = bidId;
        this.companyName = companyName;
        this.bidAmount = bidAmount;
        this.submissionTime = submissionTime;
    }

    public String getRank() {
        return rank;
    }

    public Long getBidId() {
        return bidId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public BigDecimal getBidAmount() {
        return bidAmount;
    }

    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }
}