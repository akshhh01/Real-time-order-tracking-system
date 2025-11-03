package com.order.app.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.order.app.dto.OrderAddressDto;
import com.order.app.dto.OrderItemRequest;
import com.order.app.dto.OrderItemResponse;
import com.order.app.dto.OrderRequest;
import com.order.app.dto.OrderResponse;
import com.order.app.enums.NotificationType;
import com.order.app.enums.OrderStatus;
import com.order.app.enums.Role;
import com.order.app.exceptions.ResourceNotFoundException;
import com.order.app.model.Address;
import com.order.app.model.Notification;
import com.order.app.model.Order;
import com.order.app.model.OrderItem;
import com.order.app.model.Product;
import com.order.app.model.User;
import com.order.app.repositories.OrderAddressRepo;
import com.order.app.repositories.OrderItemRepository;
import com.order.app.repositories.OrderRepository;
import com.order.app.repositories.ProductRepository;
import com.order.app.repositories.UserRepository;
import com.order.app.service.interfaces.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

	@Autowired
	private OrderAddressRepo addressRepo;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private OrderItemRepository orderItemRepository;

	@Autowired
	private ModelMapper mapper;
	@Autowired
	private NotificationService notificationService;

	private List<OrderItemResponse> mapItem(List<OrderItem> request) {
		return request.stream().map(r -> new OrderItemResponse(r.getId(), r.getOrder().getId(), r.getProduct().getId(),
				r.getProduct().getName(), r.getQuantity(), r.getUnitPrice())).collect(Collectors.toList());
	}

	private List<OrderResponse> mapOrder(List<Order> request) {
		return request.stream()
				.map(r -> new OrderResponse(r.getId(), r.getUser().getId(), r.getUser().getUsername(), r.getCreateAt(),
						r.getStatus().name(), r.getPaymentType(), r.getTotalAmmount(), mapItem(r.getOrderItems()),
						r.getAddress()))
				.collect(Collectors.toList());
	}

	@Override
	public OrderAddressDto addAddress(OrderAddressDto addressDto) {
	    // 1️⃣ Find user
	    User user = userRepository.findById(addressDto.getUserId())
	            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

	    // 2️⃣ Get all addresses for this user
	    List<Address> addresses = addressRepo.findByUser(user);

	    // 3️⃣ Keep only 2 latest addresses → delete older ones
	    if (addresses.size() > 2) {
	        // Sort by ID (assuming smaller ID = older)
	        addresses.sort(Comparator.comparing(Address::getId));
	        for (int i = 0; i < addresses.size() - 2; i++) {	
	            addressRepo.deleteById(addresses.get(i).getId());
	        }
	    }

	    // 4️⃣ Create new Address entity
	    Address entity = Address.builder()
	            .id(addressDto.getId() != null && addressDto.getId() != 0 ? addressDto.getId() : null)
	            .fullAddress(addressDto.getFullAddress())
	            .city(addressDto.getCity())
	            .state(addressDto.getState())
	            .user(user)
	            .build();

	    // 5️⃣ Save entity
	    Address savedEntity = addressRepo.save(entity);

	    // 6️⃣ Return DTO
	    return OrderAddressDto.builder()
	            .id(savedEntity.getId())
	            .fullAddress(savedEntity.getFullAddress())
	            .city(savedEntity.getCity())
	            .state(savedEntity.getState())
	            .userId(user.getId())
	            .build();
	}


	@Override
	public OrderResponse placeOrder(OrderRequest request) {
		System.out.println(request);
		Double total = 0.0;
		Order order = new Order();
		User user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		Address address = addressRepo.findById(request.getAddressId())
				.orElseThrow(() -> new ResourceNotFoundException("address not found"));
		order.setUser(user);
		order.setCreateAt(LocalDate.now());
		order.setStatus(OrderStatus.PLACED);
		order.setPaymentType(request.getPaymentType());
		order.setAddress(address.getCity());
		List<OrderItem> items = new ArrayList<>();
		for (OrderItemRequest itemRequest : request.getOrderItems()) {
			Product product = productRepository.findById(itemRequest.getProductId())
					.orElseThrow(() -> new ResourceNotFoundException("Product not found"));

			if (itemRequest.getQuantity() > product.getStock()) {
				throw new ResourceNotFoundException("Stock not available for " + product.getName());
			}
			OrderItem item = new OrderItem();
			item.setProduct(product);
			item.setQuantity(itemRequest.getQuantity());
			item.setUnitPrice(item.getQuantity() * product.getPrice());
			item.setOrder(order);

			items.add(item);

			// Update product stock
			product.setStock(product.getStock() - itemRequest.getQuantity());
			total += item.getUnitPrice();
		}

		order.setTotalAmmount(total);
		order.setOrderItems(items);
		order = orderRepository.save(order);
		String adminMsg = "🆕 new order placed from  : " + request.getUserId() + " (check admin panel)";
        for(User user1 : userRepository.findByRole(Role.ADMIN)) {
		Notification adminNotification = new Notification();
        adminNotification.setMessage(adminMsg);
        adminNotification.setReferenceId(order.getId());
        adminNotification.setType(NotificationType.ORDER);
        adminNotification.setUser(user1);
        notificationService.sendToRole("admin", adminNotification);
        }
		return mapper.map(order, OrderResponse.class);
	}

	@Override
	public OrderResponse getOrderById(Long orderId) {
		Order r = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
		return new OrderResponse(r.getId(), r.getUser().getId(), r.getUser().getUsername(), r.getCreateAt(),
				r.getStatus().name(), r.getPaymentType(), r.getTotalAmmount(), mapItem(r.getOrderItems()),
				r.getAddress());
	}

	@Override
	public List<OrderResponse> getOrdersByUser(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return mapOrder(orderRepository.findByUser(user));
	}

	@Override
	public void updateOrderStatus(Long orderId, String status) {
	    Order order = orderRepository.findById(orderId)
	            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

	    order.setStatus(OrderStatus.valueOf(status));

	    // customer notify
	    if(status.equals(OrderStatus.RETURNED.name()) ||status.equals(OrderStatus.CANCELLED.name()) ) {
	        for(User user1 : userRepository.findByRole(Role.ADMIN)) {
	        	   // admin notify
	            Notification adminNotification = new Notification();
	            adminNotification.setMessage("Order #" + orderId + " status updated to: " + status);
	            adminNotification.setReferenceId(orderId);
	            adminNotification.setType(NotificationType.ORDER);
	             adminNotification.setUser(user1);
	            notificationService.sendToRole("admin", adminNotification);
	            }
	    }else {
        Notification customerNotification = new Notification();
        customerNotification.setMessage("Your order #" + orderId + " status changed to: " + status);
        customerNotification.setReferenceId(orderId);
        customerNotification.setType(NotificationType.ORDER);
        customerNotification.setUser(order.getUser());
        notificationService.sendToUser(customerNotification);
	    }
	    orderRepository.save(order);
	}


	@Override
	public List<OrderResponse> getAllOrders() {
		return mapOrder(orderRepository.findAll());

	}

	@Override
	public Double getRevenue(String type) {
		LocalDate now = LocalDate.now();
		List<Order> orders;

		switch (type.toLowerCase()) {
		case "week":
			orders = orderRepository.findByCreateAtBetween(now.minusDays(7), now);
			break;
		case "day":
			orders = orderRepository.findByCreateAt(now);
			break;
		default:
			orders = orderRepository.findAll();
		}

		return orders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED).mapToDouble(Order::getTotalAmmount)
				.sum();
	}

	@Override
	public Map<String, Object> getTotalSale() {
		List<Order> orders = orderRepository.findAll();
		Map<String, Object> map = new HashMap<>();
		map.put("delivered", orders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED)
				.mapToDouble(Order::getTotalAmmount).sum());
		map.put("returned", orders.stream().filter(o -> o.getStatus() == OrderStatus.RETURNED)
				.mapToDouble(Order::getTotalAmmount).sum());
		map.put("total", orders.stream().mapToDouble(Order::getTotalAmmount).sum());
		return map;
	}

	@Override
	public Integer getTotalItem(String type) {
		LocalDate now = LocalDate.now();
		List<Order> orders;

		switch (type.toLowerCase()) {
		case "week":
			orders = orderRepository.findByCreateAtBetween(now.minusDays(7), now);
			break;
		case "day":
			orders = orderRepository.findByCreateAt(now);
			break;
		default:
			orders = orderRepository.findAll();
		}

		return orders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED)
				.flatMap(o -> orderItemRepository.findByOrder(o).stream()).mapToInt(OrderItem::getQuantity).sum();
	}

	@Override
	public List<OrderResponse> findOrderInWeek() {
		LocalDate now = LocalDate.now();
		return getByDate(now.minusDays(7), now);
	}

	@Override
	public List<OrderResponse> getByStatus(String status) {
		OrderStatus os = OrderStatus.valueOf(status);
		return mapOrder(orderRepository.findByStatus(os));
	}

	@Override
	public List<OrderResponse> getByDate(LocalDate start, LocalDate end) {
		return mapOrder(orderRepository.findByCreateAtBetween(start, end));
	}

	@Override
	public List<OrderResponse> getDataBefore30Days() {
		LocalDate now = LocalDate.now();
		return getByDate(now.minusDays(30), now);
	}

	@Override
	public List<OrderResponse> getOrderHistoryByUser(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return getOrdersByUser(userId);
	}

	@Override
	public byte[] generateInvoice(Long orderId) {
		return ("Invoice for Order #" + orderId).getBytes();
	}
	
	
    @Override
    public List<OrderResponse> getRecentSales() {
        
        // 1️⃣ Get the most recent OrderItem
        Order latestItem = orderRepository.findFirstByOrderByIdDesc();
//        System.out.println();
        if (latestItem == null) {
            return new ArrayList<>();  // Return empty list if no data present
        }
        
        Long latestId = latestItem.getId();

        List<OrderResponse> responses = new ArrayList<>();

        // 2️⃣ Loop last 7 IDs (assuming IDs are sequential)
        for (long i = latestId; i > latestId - 7 && i > 0; i--) {
            orderRepository.findById(i).ifPresent(r -> {
                responses.add(new OrderResponse(r.getId(), r.getUser().getId(), r.getUser().getUsername(), r.getCreateAt(),
						r.getStatus().name(), r.getPaymentType(), r.getTotalAmmount(), mapItem(r.getOrderItems()),
						r.getAddress()));
            });
        }
        System.out.println(responses);
        return responses;
    }

}
