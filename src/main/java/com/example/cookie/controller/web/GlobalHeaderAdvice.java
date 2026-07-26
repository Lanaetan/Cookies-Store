package com.example.cookie.controller.web;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.cookie.entity.User;
import com.example.cookie.service.CartService;
import com.example.cookie.service.UserService;

@ControllerAdvice
public class GlobalHeaderAdvice {

	private CartService cartService;
	private UserService userService;

	GlobalHeaderAdvice(CartService cartService, UserService userService) {
		this.cartService = cartService;
		this.userService = userService;
	}

	@ModelAttribute("cartCount")
	public int getGlobalCartCount(Principal principal) {
		// 1. Handle unauthenticated / guest users safely
	    if (principal == null) {
	        return 0;
	    }

	    // 2. Fetch logged-in user and return count
	    String email = principal.getName();
	    User user = userService.getUserByEmail(email);

	    return cartService.getTotalItemsByUserId(user.getId());
	}
}
