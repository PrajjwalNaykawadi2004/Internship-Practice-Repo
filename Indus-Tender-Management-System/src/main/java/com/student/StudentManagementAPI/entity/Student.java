package com.student.StudentManagementAPI.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Student
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 50, message = "Name must be between 3 and 50 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "Course is required")
    private String course;

    @NotNull(message = "Age is required")
    private Integer age;

    private String contact;

    private String address;

    // Getters

    public Integer getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public String getEmail()
    {
        return email;
    }

    public String getDepartment()
    {
        return department;
    }

    public String getCity()
    {
        return city;
    }

    public String getCourse()
    {
        return course;
    }

    public Integer getAge()
    {
        return age;
    }

    public String getContact()
    {
        return contact;
    }

    public String getAddress()
    {
        return address;
    }

    // Setters

    public void setId(Integer id)
    {
        this.id = id;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public void setDepartment(String department)
    {
        this.department = department;
    }

    public void setCity(String city)
    {
        this.city = city;
    }

    public void setCourse(String course)
    {
        this.course = course;
    }

    public void setAge(Integer age)
    {
        this.age = age;
    }

    public void setContact(String contact)
    {
        this.contact = contact;
    }

    public void setAddress(String address)
    {
        this.address = address;
    }
}