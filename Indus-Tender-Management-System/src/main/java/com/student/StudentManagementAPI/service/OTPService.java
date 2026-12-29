package com.student.StudentManagementAPI.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OTPService
{
    private final Map<String, String> otpStorage = new HashMap<>();

    public String generateOTP(String email)
    {
        Random random = new Random();

        String otp = String.valueOf(100000 + random.nextInt(900000));

        otpStorage.put(email, otp);

        return otp;
    }

    public boolean verifyOTP(String email, String otp)
    {
        if(!otpStorage.containsKey(email))
        {
            return false;
        }

        return otpStorage.get(email).equals(otp);
    }

    public void removeOTP(String email)
    {
        otpStorage.remove(email);
    }
}
