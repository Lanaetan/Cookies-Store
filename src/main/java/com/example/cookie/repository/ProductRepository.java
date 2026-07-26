package com.example.cookie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cookie.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer>{
	
	// Search by name (case-insensitive substring match)
	List<Product> findByNameContainingIgnoreCase(String keyword);
	
	List<Product> findAllByOrderByNameAsc();
}
