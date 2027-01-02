package com.student.StudentManagementAPI.controller;

import com.student.StudentManagementAPI.dto.LoginResponse;
import com.student.StudentManagementAPI.entity.User;
import com.student.StudentManagementAPI.service.AuthService;
import com.student.StudentManagementAPI.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;
import com.student.StudentManagementAPI.dto.ChangePasswordRequest;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import com.student.StudentManagementAPI.dto.ForgotPasswordRequest;
import com.student.StudentManagementAPI.dto.VerifyOtpRequest;
import com.student.StudentManagementAPI.dto.ResetPasswordRequest;
import jakarta.servlet.http.HttpServletRequest;
import com.student.StudentManagementAPI.dto.ProcurementOfficerRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import com.student.StudentManagementAPI.dto.VendorRegistrationRequest;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/auth")
@CrossOrigin("*")
public class AuthController
{
    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody User user, HttpServletRequest request)
    {
        return authService.register(user, request);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody User user, HttpServletRequest request)
    {
        return authService.login(user, request);
    }

    @PostMapping("/logout")
    public String logout(
            Authentication authentication,
            HttpServletRequest request)
    {
        String username = authentication.getName();

        return authService.logout(username, request);
    }

    // Get All Users
    @GetMapping("/users")
    public  List<User> getAllUsers()
    {
        return authService.getAllUsers();
    }

    // Search User
    @GetMapping("/search")
    public List<User> searchUsers(@RequestParam String username)
    {
        return authService.searchUsers(username);
    }

    // Update User
    @PutMapping("/update/{id}")
    public String updateUser(@PathVariable Long id, @RequestBody User user)
    {
        return authService.updateUser(id, user);
    }

    // Update Own Profile
    @PutMapping("/update-profile/{username}")
    public String updateProfile(@PathVariable String username,
                                @RequestBody User user)
    {
        return authService.updateProfile(username, user);
    }

    //Upload Profile Photo
    @PostMapping("/uploadPhoto/{id}")
    public String uploadPhoto(@PathVariable Long id,
                              @RequestParam("file") MultipartFile file)
    {
        return authService.uploadPhoto(id, file);
    }

    // Delete User
    @DeleteMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id)
    {
        return authService.deleteUser(id);
    }

    @GetMapping("/filter")
    public List<User>filterByStatus(@RequestParam String status)
    {
        return authService.filterByStatus(status);
    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @RequestBody ChangePasswordRequest passwordRequest,
            Authentication authentication,
            HttpServletRequest httpRequest)
    {
        String username = authentication.getName();

        String result = authService.changePassword(
                username,
                passwordRequest.getCurrentPassword(),
                passwordRequest.getNewPassword(),
                passwordRequest.getConfirmPassword(),
                httpRequest
        );

        if(result.equals("Password Changed Successfully"))
        {
            return ResponseEntity.ok(result);
        }

        return ResponseEntity.badRequest().body(result);
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody ForgotPasswordRequest request)
    {
        return authService.forgotPassword(request);
    }

    @PostMapping("/verify-otp")
    public String verifyOTP(@RequestBody VerifyOtpRequest request)
    {
        return authService.verifyOTP(request);
    }

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestBody ResetPasswordRequest request,
            HttpServletRequest httpRequest)
    {
        return authService.resetPassword(request, httpRequest);
    }

    @PostMapping("/register-procurement-officer")
    @PreAuthorize("hasRole('ADMIN')")
    public String registerProcurementOfficer(
            @RequestBody ProcurementOfficerRequest request,
            HttpServletRequest httpRequest) {

        return authService.registerProcurementOfficer(request, httpRequest);
    }

    @PostMapping("/register-vendor")
    @PreAuthorize("hasRole('ADMIN')")
    public String registerVendor(
            @RequestBody VendorRegistrationRequest request,
            HttpServletRequest httpRequest) {

        return authService.registerVendor(request, httpRequest);
    }
}
