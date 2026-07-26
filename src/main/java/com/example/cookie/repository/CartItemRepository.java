package com.example.cookie.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cookie.entity.CartItem;
import com.example.cookie.entity.Product;
import com.example.cookie.entity.User;

public interface CartItemRepository extends JpaRepository<CartItem, Integer>{

	Optional<CartItem> findByUserAndProduct(User user, Product product);
	
	Optional<List<CartItem>> findAllByUser(User user);
	
}
