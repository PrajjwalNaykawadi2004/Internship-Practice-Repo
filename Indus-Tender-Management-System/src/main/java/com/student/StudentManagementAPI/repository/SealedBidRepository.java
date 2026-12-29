package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.SealedBid;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SealedBidRepository extends JpaRepository<SealedBid, Long>
{
    boolean existsByVendorVendorIdAndTenderTenderId(
            Long vendorId,
            Long tenderId
    );

    List<SealedBid> findByTenderTenderId(Long tenderId);
}
