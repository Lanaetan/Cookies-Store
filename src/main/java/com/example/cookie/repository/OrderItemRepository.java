package com.example.cookie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cookie.entity.Order;
import com.example.cookie.entity.OrderItem;
import com.example.cookie.entity.User;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer>{

	public List<OrderItem> findByOrder(Order order);
	
	public List<OrderItem> findByOrderUser(User user);
	
	public List<OrderItem> findByOrderUserOrderByOrderOrderDateDesc(User user);
}
