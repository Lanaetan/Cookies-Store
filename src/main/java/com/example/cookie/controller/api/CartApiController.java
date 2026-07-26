package com.example.cookie.controller.api;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.cookie.entity.User;
import com.example.cookie.service.CartService;
import com.example.cookie.service.UserService;

@RestController
@RequestMapping("/api/carts")
public class CartApiController {

	private final CartService cartService;
	private final UserService userService;

	public CartApiController(CartService cartService, UserService userService) {
		this.cartService = cartService;
		this.userService = userService;
	}

	@PostMapping("/add")
	public ResponseEntity<Map<String, Integer>> addCartItem(@RequestParam int productId, @RequestParam int quantity,
			Principal principal) {
		User user = userService.getUserByEmail(principal.getName());

		cartService.addOrUpdateItem(user.getId(), productId, quantity);
		int cartCount = cartService.getTotalItemsByUserId(user.getId());

		return ResponseEntity.ok(Map.of("cartCount", cartCount));
	}

	@PostMapping("/update")
	public ResponseEntity<Map<String, Object>> updateCartItem(@RequestParam int productId, @RequestParam int quantity,
			Principal principal) {
		User user = userService.getUserByEmail(principal.getName());

		cartService.updateItemQuantity(user.getId(), productId, quantity);

		double itemSubtotal = 0;
		if (quantity > 0) {
			itemSubtotal = cartService.getItemSubtotal(user.getId(), productId);
		}

		Map<String, Object> response = Map.of("productId", productId, "newQuantity", quantity, "itemSubtotal",
				itemSubtotal);

		return ResponseEntity.ok(response);
	}

	@DeleteMapping("/delete")
	public ResponseEntity<Object> deleteCartItem(@RequestParam int productId, Principal principal) {
		User user = userService.getUserByEmail(principal.getName());
		cartService.deleteItem(user.getId(), productId);

		return ResponseEntity.ok().build(); // Send 200 OK back to JS
	}

}
