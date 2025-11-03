package com.order.app.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.dto.NotificationDTO;
import com.order.app.dto.RegisterRequest;
import com.order.app.dto.UserResponse;
import com.order.app.model.Notification;
import com.order.app.service.impl.NotificationService;
import com.order.app.service.interfaces.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@SecurityRequirement(name = "bearer-key")
@RestController
@RequestMapping("/api/user")
public class UserController {

	@Autowired
	private UserService userService;
	
	 @Autowired
	    private NotificationService notificationService;
	 
	 
	 
	 @DeleteMapping("/notifications/{userId}")
	 public ResponseEntity<?> deleteNotificationsByUser(@PathVariable Long userId) {
		 notificationService.deleteByUser(userId);
		return ResponseEntity.ok(Map.of("message" , "notifications deleted"));
	 }
	 
	 @GetMapping("/notifications/{userId}")
	 public ResponseEntity<List<NotificationDTO>> getNotifications(@PathVariable Long userId) {
		 System.out.println("notification   =====");
	     return ResponseEntity.ok(userService.getNotification(userId));
	 }
	 
	 @DeleteMapping("/notification/{id}")
	 public ResponseEntity<?> deleteNotificationById(@PathVariable Long id) {
		 notificationService.deleteById(id);
		return ResponseEntity.ok(Map.of("message" , "notification deleted"));
	 }


	// Get profile of authenticated user
	@GetMapping("/profile")
	public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null) {
			return ResponseEntity.status(401).build();
		}
		System.out.println(userService.getProfile(userDetails.getUsername()));
		return ResponseEntity.ok(userService.getProfile(userDetails.getUsername()));
	}

	// Get all users (Admin only)
	@GetMapping
	public ResponseEntity<List<UserResponse>> getAllUsers() {
		return ResponseEntity.ok(userService.getAllUsers());
	}

	// Get user by ID (Admin only)
	@GetMapping("/{id}")
	public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
		return ResponseEntity.ok(userService.getUserById(id));
	}

	// Update user (Admin only)
	@PutMapping("/{id}")
	public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
			@Valid @RequestBody RegisterRequest updatedRequest) {
		 String adminMsg = "🆕 user updated their profile: " + updatedRequest.getEmail() + " (check admin panel)";
	      

//	        notificationService.sendToRole("admin", adminMsg);
		return ResponseEntity.ok(userService.updateUser(id, updatedRequest));
	}
	

}
