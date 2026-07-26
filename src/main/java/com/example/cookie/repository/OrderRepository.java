package com.example.cookie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cookie.entity.Order;
import com.example.cookie.entity.User;

public interface OrderRepository extends JpaRepository<Order, Integer>{

	public List<Order> findByUser(User user);
}
