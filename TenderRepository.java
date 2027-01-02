package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.Tender;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenderRepository extends JpaRepository<Tender, Long> {
}
