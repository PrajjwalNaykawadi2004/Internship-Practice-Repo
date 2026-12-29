package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long>
{
    User findByUsername(String username);

    User findByEmail(String email);

    List<User>findByUsernameContainingIgnoreCase(String username);

    List<User>findByStatusAndIsDeleted(String status, String isDeleted);

    List<User>findByIsDeleted(String isDeleted);

    List<User>findByUsernameContainingIgnoreCaseAndIsDeleted(String username, String isDeleted);
}
