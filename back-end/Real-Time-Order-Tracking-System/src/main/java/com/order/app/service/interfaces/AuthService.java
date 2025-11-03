package com.order.app.service.interfaces;
import java.util.Map;

import com.order.app.dto.LoginRequest;
import com.order.app.dto.OtpVerificationRequest;
import com.order.app.dto.RegisterRequest;

public interface AuthService {
    String register(RegisterRequest request);
    boolean verifyOtp(OtpVerificationRequest request);
    Map<String, Object> login(LoginRequest request);
	String sendOtp(String email);
	String changePass(String email, String password);
}
