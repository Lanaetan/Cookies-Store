package com.example.cookie.controller.web;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.cookie.entity.CartItem;
import com.example.cookie.entity.User;
import com.example.cookie.service.CartService;
import com.example.cookie.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/carts")
public class CartController {

	private final CartService cartService;
	private final UserService userService;

	public CartController(CartService cartService, UserService userService) {
		this.cartService = cartService;
		this.userService = userService;
	}

	@GetMapping({ "", "/" })
	public String showCartPage(Model model, HttpSession session, Principal principal) {
		String email = principal.getName();
		User user = userService.getUserByEmail(email);
		int sessionUserId = user.getId();

		List<CartItem> cartItems = cartService.getCartItemsByUserId(sessionUserId);

		double shippingFee = cartItems.isEmpty() ? 0.0 : 6.00;

		model.addAttribute("cartItems", cartItems);
		model.addAttribute("shippingFee", shippingFee);

		return "carts/cart";
	}

}
