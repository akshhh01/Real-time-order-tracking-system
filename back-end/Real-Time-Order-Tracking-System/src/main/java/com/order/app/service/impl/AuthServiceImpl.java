package com.order.app.service.impl;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.order.app.dto.LoginRequest;
import com.order.app.dto.OtpVerificationRequest;
import com.order.app.dto.RegisterRequest;
import com.order.app.dto.UserResponse;
import com.order.app.enums.NotificationType;
import com.order.app.enums.Role;
import com.order.app.exceptions.ResourceNotFoundException;
import com.order.app.model.Notification;
import com.order.app.model.User;
import com.order.app.repositories.UserRepository;
import com.order.app.service.interfaces.AuthService;
import com.order.app.service.interfaces.IEmailService;
import com.order.app.utils.JwtTokenUtils;



@Service
public class AuthServiceImpl implements AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private JwtTokenUtils jwtUtil;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ModelMapper modelMapper;
    @Autowired private IEmailService emailService;
    @Autowired private ModelMapper mapper;
    @Autowired
    private NotificationService notificationService;
    private Map<String, String> otpStore = new HashMap<>();
    private Map<String, RegisterRequest> pendingUsers = new HashMap<>();
    

    @Override
    public String register(RegisterRequest request) {
        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new ResourceNotFoundException("Email already registered!");
        }
        // Generate OTP & store temporarily
        String otp = generateOtp();
        otpStore.put(request.getEmail(), otp);

        // Store user registration temporarily
        pendingUsers.put(request.getEmail(), request);

        emailService.sendMail(request.getEmail(), "Your verification code is: " + otp);
        return "OTP sent to your email!" + otp;
    }

    @Override
    public boolean verifyOtp(OtpVerificationRequest request) {
        String savedOtp = otpStore.get(request.getEmail());
        if(savedOtp == null || !savedOtp.equals(request.getOtp())) {
            throw new ResourceNotFoundException("Invalid OTP!");
        }
        RegisterRequest regReq = pendingUsers.get(request.getEmail());
        if(regReq == null) throw new ResourceNotFoundException("No pending registration found!");
        User user = modelMapper.map(regReq, User.class);
        user.setPasswordHash(passwordEncoder.encode(regReq.getPassword()));
        user.setCreatedAt(LocalDate.now());
        user.setRole(Role.CUSTOMER);
        user.setActive(true);
        user = userRepository.save(user);
        otpStore.remove(request.getEmail());
        pendingUsers.remove(request.getEmail());
        String adminMsg = "🆕 New user registered: " + request.getEmail() + " (check admin panel)";
        for(User user1 : userRepository.findByRole(Role.ADMIN)) {
		Notification adminNotification = new Notification();
		adminNotification.setCreatedAt(LocalDateTime.now());
        adminNotification.setMessage(adminMsg);
        adminNotification.setReferenceId(user.getId());
        adminNotification.setType(NotificationType.USER);
        adminNotification.setUser(user1);
        notificationService.sendToRole("admin", adminNotification);
        }
        return true;
    }

    @Override
    public Map<String, Object> login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("user not found ! "+loginRequest.getEmail()));
        
        if(passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())){
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
            return Map.of("token", jwtUtil.generateToken(authentication.getName()), "user", mapper.map(user, UserResponse.class));
        }
        throw new ResourceNotFoundException("Incorrect password!");
    }

    @Override
    public String sendOtp(String email) {
        String otp = generateOtp();
        otpStore.put(email, otp);
        emailService.sendMail(email, "Your verification code is: " + otp);
        return otp;
    }

    @Override
    public String changePass(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(password));
        userRepository.save(user);
        return password;
    }

    private String generateOtp() {
        return String.valueOf(new Random().nextInt(9000) + 1000);
    }
}

