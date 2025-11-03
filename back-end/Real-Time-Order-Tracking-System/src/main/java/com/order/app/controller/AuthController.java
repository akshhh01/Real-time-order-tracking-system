package com.order.app.controller;


import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.dto.LoginRequest;
import com.order.app.dto.OtpVerificationRequest;
import com.order.app.dto.RegisterRequest;
import com.order.app.service.impl.NotificationService;
import com.order.app.service.interfaces.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private NotificationService notificationService;

    // Step 1: Start registration – send OTP
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody @Valid RegisterRequest request) {
    	System.out.println(request);

        return ResponseEntity.ok(authService.register(request));
    }

    // Step 2: Verify OTP – complete registration
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody @Valid OtpVerificationRequest request) {
       System.out.println(request);
    	authService.verifyOtp(request);
        return ResponseEntity.ok("Email verified successfully!");
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request) {
    	System.out.println("login request =====  " + request);
        return ResponseEntity.ok(authService.login(request));
    }

    // Request OTP only (for forgot password or testing)
    @GetMapping("/otp/{email}")
    public ResponseEntity<?> sendOtp(@PathVariable String email) {
        String otpSent = authService.sendOtp(email);
        return ResponseEntity.ok(Map.of("message", "OTP sent to email", "otp", otpSent));
    }

    // Forgot password
    @PostMapping("/forgot/{email}/{password}")
    public ResponseEntity<?> forgot(@PathVariable String email, @PathVariable String password) {
        String changed = authService.changePass(email, password);
        String adminMsg = " this user changed their password : " +email ;
        

//        notificationService.sendToRole("admin", adminMsg);
        return ResponseEntity.ok(Map.of("message", "Your password changed successfully!", "password", changed));
    }
}
