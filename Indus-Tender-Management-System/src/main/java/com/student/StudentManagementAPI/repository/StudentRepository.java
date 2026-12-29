package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer>
{
    List<Student>findByName(String name);

    List<Student>findByEmail(String email);

    List<Student>findByDepartment(String department);

    List<Student>findByCity(String city);
}
