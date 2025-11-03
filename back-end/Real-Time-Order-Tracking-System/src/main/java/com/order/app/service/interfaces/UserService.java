package com.order.app.service.interfaces;
import java.util.List;

import com.order.app.dto.NotificationDTO;
import com.order.app.dto.RegisterRequest;
import com.order.app.dto.UserResponse;

public interface UserService {
	
    UserResponse getProfile(String email);
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, RegisterRequest request);
	List<NotificationDTO> getNotification(Long id);
}
