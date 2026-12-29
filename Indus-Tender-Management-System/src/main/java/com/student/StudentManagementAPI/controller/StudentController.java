package com.student.StudentManagementAPI.controller;

import com.student.StudentManagementAPI.entity.Student;
import com.student.StudentManagementAPI.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/students")
public class StudentController
{
    @Autowired
    private StudentService studentService;

    // Add Student
    @PostMapping
    public ResponseEntity<Student> addStudent(
            @Valid @RequestBody Student student,
            Authentication authentication,
            HttpServletRequest request)
    {
        System.out.println("Age = " + student.getAge());

        String username = authentication.getName();

        Student savedStudent = studentService.addStudent(
                student,
                username,
                request
        );

        return new ResponseEntity<>(savedStudent, HttpStatus.CREATED);
    }

    // Get All Students
    @GetMapping
    public ResponseEntity<List<Student>>getAllStudent()
    {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // Get Student By id
    @GetMapping("/{id}")
    public ResponseEntity<?>getStudentById(@PathVariable Integer id)
    {
        Optional<Student> student = studentService.getStudentById(id);

        if(student.isPresent())
        {
            return ResponseEntity.ok(student.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student Not Found");
    }

    // Update Student
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Integer id,
            @Valid @RequestBody Student student,
            Authentication authentication,
            HttpServletRequest request)
    {
        String username = authentication.getName();

        return ResponseEntity.ok(
                studentService.updateStudent(
                        id,
                        student,
                        username,
                        request
                )
        );
    }

    // Delete Student
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable Integer id,
            Authentication authentication,
            HttpServletRequest request)
    {
        String username = authentication.getName();

        return ResponseEntity.ok(
                studentService.deleteStudent(
                        id,
                        username,
                        request
                )
        );
    }

    // Search By Email
    @GetMapping("/email/{email}")
    public List<Student>searchByEmail(@PathVariable String email)
    {
        return studentService.searchByEmail(email);
    }

    // Search By Department
    @GetMapping("/department/{department}")
    public List<Student>searchByDepartment(@PathVariable String department)
    {
        return studentService.searchByDepartment(department);
    }

    // Search By City
    @GetMapping("/city/{city}")
    public List<Student>searchByCity(@PathVariable String city)
    {
        return studentService.searchByCity(city);
    }

    // Pagination
    @GetMapping("/page/{pageNo}/{pageSize}")
    public Page<Student>getStudentWithPagination(@PathVariable int pageNo,@PathVariable int pageSize)
    {
        return studentService.getStudentWithPagination(pageNo, pageSize);
    }

    // Sorting Ascending
    @GetMapping("/sortAsc/{field}")
    public List<Student>getStudentSortAsc(@PathVariable String field)
    {
        return studentService.getStudentSortAsc(field);
    }

    // Sorting Descending
    @GetMapping("/sortDesc/{field}")
    public List<Student>getStudentDesc(@PathVariable String field)
    {
        return studentService.getStudentDesc(field);
    }

    // Total Students Count
    @GetMapping("/count")
    public ResponseEntity<Long> getStudentCount()
    {
        return ResponseEntity.ok(studentService.getStudentCount());
    }
}
