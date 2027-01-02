package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
}
