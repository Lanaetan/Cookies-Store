package com.example.cookie.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.cookie.entity.CartItem;
import com.example.cookie.entity.Product;
import com.example.cookie.entity.User;
import com.example.cookie.repository.CartItemRepository;

@Service
public class CartService {
	private final CartItemRepository cartItemRepo;
	private final ProductService productService;
	private final UserService userService;

	public CartService(CartItemRepository cartItemRepo, ProductService productService, UserService userService) {
		this.cartItemRepo = cartItemRepo;
		this.productService = productService;
		this.userService = userService;
	}

	@Transactional(readOnly = true)
	public List<CartItem> getCartItemsByUserId(int userId) {
		User user = userService.getUserById(userId);

		return cartItemRepo.findAllByUser(user).orElse(List.of()); // Returns an empty list if no items are found
	}

	@Transactional(readOnly = true)
	public int getTotalItemsByUserId(int userId) {
		// return
		// getCartItemsByUserId(userId).stream().mapToInt(CartItem::getQuantity).sum();
		return getCartItemsByUserId(userId).size();
	}

	@Transactional(readOnly = true)
	public List<CartItem> getItemsByUserId(int userId) {
		User user = userService.getUserById(userId);

		List<CartItem> cartItems = cartItemRepo.findAllByUser(user).orElse(new ArrayList<>());

		return cartItems;
	}

	@Transactional(readOnly = true)
	public List<CartItem> getCartItemsByUserIdAndProductIds(int userId, List<Integer> selectedProductIds) {
		List<CartItem> cartItems = new ArrayList<>();

		User user = userService.getUserById(userId);

		for (int productId : selectedProductIds) {
			Product product = productService.getProductById(productId);
			CartItem cartItem = cartItemRepo.findByUserAndProduct(user, product)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
			cartItems.add(cartItem);
		}
		return cartItems;
	}

	@Transactional
	public void addOrUpdateItem(int userId, int productId, int quantity) {
		User user = userService.getUserById(userId);

		Product product = productService.getProductById(productId);

		Optional<CartItem> existingItem = cartItemRepo.findByUserAndProduct(user, product);

		if (existingItem.isPresent()) {
			CartItem item = existingItem.get();
			item.setQuantity(item.getQuantity() + quantity);
			cartItemRepo.save(item);
		} else {
			CartItem newItem = new CartItem();
			newItem.setUser(user);
			newItem.setProduct(product);
			newItem.setQuantity(quantity);
			cartItemRepo.save(newItem);
		}
	}

	public void updateItemQuantity(int userId, int productId, int quantity) {
		User user = userService.getUserById(userId);

		Product product = productService.getProductById(productId);

		Optional<CartItem> optionalCartItem = cartItemRepo.findByUserAndProduct(user, product);

		if (optionalCartItem.isPresent()) {
			CartItem cartItem = optionalCartItem.get();
			if (quantity <= 0) {
				cartItemRepo.delete(cartItem);
			} else {
				cartItem.setQuantity(quantity);
				cartItemRepo.save(cartItem);
			}
		}
	}

	public CartItem getCartItemByUserAndProduct(User user, Product product) {
		return cartItemRepo.findByUserAndProduct(user, product)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
	}

	public void deleteItem(int userId, int productId) {
		User user = userService.getUserById(userId);
		Product product = productService.getProductById(productId);
		CartItem cartItem = getCartItemByUserAndProduct(user, product);

		cartItemRepo.delete(cartItem);
	}

	public double getItemSubtotal(int userId, int productId) {
		User user = userService.getUserById(userId);
		Product product = productService.getProductById(productId);
		CartItem cartItem = getCartItemByUserAndProduct(user, product);

		return cartItem.getQuantity() * product.getPrice();
	}

}
