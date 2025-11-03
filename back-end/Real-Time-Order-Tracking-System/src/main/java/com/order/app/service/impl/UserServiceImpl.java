package com.order.app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.order.app.dto.NotificationDTO;
import com.order.app.dto.OrderAddressDto;
import com.order.app.dto.OrderItemResponse;
import com.order.app.dto.OrderResponse;
import com.order.app.dto.RegisterRequest;
import com.order.app.dto.UserResponse;
import com.order.app.exceptions.ResourceNotFoundException;
import com.order.app.model.Address;
import com.order.app.model.Order;
import com.order.app.model.OrderItem;
import com.order.app.model.User;
import com.order.app.repositories.NotificationRepo;
import com.order.app.repositories.UserRepository;
import com.order.app.service.interfaces.UserService;

@Service
public class UserServiceImpl implements UserService {


	@Autowired
	private UserRepository userRepository;
    @Autowired private ModelMapper mapper;
    @Autowired private NotificationRepo notificationRepo;

    
    private List<OrderAddressDto> mapAddress(List<Address> request) {
    	return request.stream().map( r -> new OrderAddressDto(r.getId(),r.getFullAddress(),r.getCity(),r.getState(),r.getUser().getId())).collect(Collectors.toList());
    }
    
    private List<OrderResponse> mapOrder(List<Order> request){
    	return request.stream().map(r -> new OrderResponse(r.getId(),r.getUser().getId(),r.getUser().getUsername(),r.getCreateAt(),r.getStatus().name(),r.getPaymentType(),r.getTotalAmmount(),mapItem(r.getOrderItems()),r.getAddress())).collect(Collectors.toList());
    }
    
	private UserResponse mapToResponse(User user) {
		return new UserResponse(user.getId(), user.getUsername(), user.getEmail(),user.getMobile(),user.getPasswordHash(),user.getCreatedAt(), user.getRole().name(),user.isActive(),mapOrder(user.getOrders()),mapAddress(user.getAddresses()));
	}
	
	private List<OrderItemResponse> mapItem(List<OrderItem> request){
		return request.stream().map(r -> new OrderItemResponse(r.getId(),r.getOrder().getId(),r.getProduct().getId(),r.getProduct().getName(),r.getQuantity(),r.getUnitPrice())).collect(Collectors.toList());
	}

	@Override
	public UserResponse getProfile(String email) {
	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
	    return mapper.map(user, UserResponse.class);
	}


	@Override
	public List<UserResponse> getAllUsers() {
		return userRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
	}

	@Override
	public UserResponse getUserById(Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return mapToResponse(user);
	}

	@Override
	public UserResponse updateUser(Long id, RegisterRequest request) {
		User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

		user.setUsername(request.getUsername());
		user.setEmail(request.getEmail());

		return mapToResponse(userRepository.save(user));
	}
	
	@Override
	public List<NotificationDTO> getNotification(Long id) {
	    User user = userRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

	    return notificationRepo.findByUser(user)
	            .stream()
	            .map(NotificationDTO::new)
	            .collect(Collectors.toList());
	}


}
