package com.example.cookie.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cookie.entity.Comment;
import com.example.cookie.entity.Product;
import com.example.cookie.entity.User;

public interface CommentRepository extends JpaRepository<Comment, Integer>{

	List<Comment> findByProduct(Product product);
	
	Optional<Comment> findByUserAndProduct(User user, Product product);

}
