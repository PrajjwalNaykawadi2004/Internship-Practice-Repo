package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.SealedBid;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SealedBidRepository extends JpaRepository<SealedBid, Long>
{
    boolean existsByVendorVendorIdAndTenderTenderId(
            Long vendorId,
            Long tenderId
    );
}
