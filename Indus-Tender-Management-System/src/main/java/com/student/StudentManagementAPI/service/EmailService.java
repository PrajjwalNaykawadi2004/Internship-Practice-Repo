package com.student.StudentManagementAPI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService
{
    @Autowired
    private JavaMailSender mailSender;

    public void sendOTP(String toEmail, String otp)
    {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);

        message.setSubject("Student Management System - Password Reset OTP");

        message.setText(
                "Hello,\n\n" +
                        "Your OTP for Password Reset is: " + otp +
                        "\n\nThis OTP is valid for 5 minutes." +
                        "\n\nThank You."
        );

        mailSender.send(message);
    }
}
