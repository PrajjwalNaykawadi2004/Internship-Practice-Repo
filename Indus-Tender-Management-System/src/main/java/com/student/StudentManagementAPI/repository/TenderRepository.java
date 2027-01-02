package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.Tender;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TenderRepository extends JpaRepository<Tender, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Tender t WHERE t.tenderId = :tenderId")
    Optional<Tender> findByIdForUpdate(
            @Param("tenderId") Long tenderId
    );
}