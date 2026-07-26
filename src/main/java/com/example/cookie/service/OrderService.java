package com.example.cookie.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.cookie.dto.CreateOrderDto;
import com.example.cookie.entity.CartItem;
import com.example.cookie.entity.Order;
import com.example.cookie.entity.OrderItem;
import com.example.cookie.entity.User;
import com.example.cookie.repository.CartItemRepository;
import com.example.cookie.repository.OrderItemRepository;
import com.example.cookie.repository.OrderRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepo;
	private final OrderItemRepository orderItemRepo;
	private final CartItemRepository cartItemRepo;
	private final UserService userService;

	public OrderService(OrderRepository orderRepo, OrderItemRepository orderItemRepo, CartItemRepository cartItemRepo,
			UserService userService) {

		this.orderRepo = orderRepo;
		this.orderItemRepo = orderItemRepo;
		this.cartItemRepo = cartItemRepo;
		this.userService = userService;
	}

	@Transactional(readOnly = true)
	public List<OrderItem> getOrderItemsByUserId(int userId) {
		User managedUser = userService.getUserById(userId);

//		return orderItemRepo.findByOrderUser(managedUser);
		return orderItemRepo.findByOrderUserOrderByOrderOrderDateDesc(managedUser);
	}
	
	public CreateOrderDto createInitialOrderDtoForCreate(User user, List<CartItem> selectedItems) {
		CreateOrderDto orderDto = new CreateOrderDto();
		orderDto.setShippingName(user.getUsername());
		orderDto.setShippingPhone(user.getPhoneNumber());
		orderDto.setCartItems(selectedItems);
		
		return orderDto;
	}

	@Transactional
	public void addOrder(int userId, CreateOrderDto orderDto) {
		User managedUser = userService.getUserById(userId);
		
		System.out.println("Shipping address: " + orderDto.getShippingAddress());

		// create order
		Order order = new Order();
		order.setOrderDate(LocalDateTime.now());
		order.setStatus("PENDING");
		order.setPaymentMethod(orderDto.getPaymentMethod());
		order.setShippingName(orderDto.getShippingName());
		order.setShippingPhone(orderDto.getShippingPhone());
		order.setShippingAddress(orderDto.getShippingAddress());
		order.setShippingPostalCode(orderDto.getShippingPostalCode());
		order.setShippingCity(orderDto.getShippingCity());
		order.setShippingState(orderDto.getShippingState());
		order.setShippingNotes(orderDto.getShippingNotes());
		order.setUser(managedUser);
		
		Order savedOrder = orderRepo.save(order);

		// create order items
		List<CartItem> selectedCartItems = orderDto.getCartItems();
		List<OrderItem> orderItems = new ArrayList<>();
		
		System.out.println("selectedCartItems: " + selectedCartItems);
		
		for (CartItem cartItem : selectedCartItems) {
			OrderItem orderItem = new OrderItem();
			orderItem.setQuantity(cartItem.getQuantity());
			orderItem.setPrice(cartItem.getProduct().getPrice());
			orderItem.setOrder(savedOrder);
			orderItem.setProduct(cartItem.getProduct());
			
			orderItems.add(orderItem);
		}
		
		orderItemRepo.saveAll(orderItems);
		
		System.out.println("after save all orderitem");

		// delete from cart
		cartItemRepo.deleteAll(selectedCartItems);
	}
}
