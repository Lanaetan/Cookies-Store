package com.example.cookie.controller.web;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.cookie.dto.CreateOrderDto;
import com.example.cookie.entity.CartItem;
import com.example.cookie.entity.OrderItem;
import com.example.cookie.entity.User;
import com.example.cookie.service.CartService;
import com.example.cookie.service.OrderService;
import com.example.cookie.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/orders")
public class OrderController {

	private final CartService cartService;
	private final OrderService orderService;
	private final UserService userService;

	public OrderController(CartService cartService, OrderService orderService, UserService userService) {
		this.cartService = cartService;
		this.orderService = orderService;
		this.userService = userService;
	}

	@PostMapping("/checkout/init")
	public String initializeCheckout(
			@RequestParam(name = "selectedProductIds", required = false) List<Integer> selectedProductIds,
			HttpSession session) {
		if (selectedProductIds == null || selectedProductIds.isEmpty()) {
			return "redirect:/carts";
		}

		// Save selected IDs in the session
		session.setAttribute("selectedProductIds", selectedProductIds);

		// Redirect to clean GET page
		return "redirect:/orders/checkout";
	}

	@GetMapping("/checkout")
	public String showCheckoutPage(HttpSession session, Model model, Principal principal) {
		@SuppressWarnings("unchecked")
		List<Integer> selectedProductIds = (List<Integer>) session.getAttribute("selectedProductIds");

		if (selectedProductIds == null || selectedProductIds.isEmpty()) {
			return "redirect:/carts";
		}

		String email = principal.getName();
		User user = userService.getUserByEmail(email);

		List<CartItem> selectedItems = cartService.getCartItemsByUserIdAndProductIds(user.getId(), selectedProductIds);

		double shippingFee = selectedItems.isEmpty() ? 0.0 : 6.00;
		double subtotal = selectedItems.stream().mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity()).sum();
		double totalPrice = subtotal + shippingFee;

		CreateOrderDto orderDto = orderService.createInitialOrderDtoForCreate(user, selectedItems);

		model.addAttribute("cartItems", selectedItems);
		model.addAttribute("subtotal", subtotal);
		model.addAttribute("shippingFee", shippingFee);
		model.addAttribute("totalPrice", totalPrice);
		model.addAttribute("orderDto", orderDto);

		return "orders/checkout";
	}

	@PostMapping("/create")
	public String createOrder(@Valid @ModelAttribute("orderDto") CreateOrderDto orderDto, BindingResult bindingResult,
			HttpSession session, Model model, Principal principal) {
		if (bindingResult.hasErrors()) {
			// 3. Retrieve selected IDs from session to rebuild page attributes
			@SuppressWarnings("unchecked")
			List<Integer> selectedProductIds = (List<Integer>) session.getAttribute("selectedProductIds");

			if (selectedProductIds != null && !selectedProductIds.isEmpty()) {
				String email = principal.getName();
				User user = userService.getUserByEmail(email);

				List<CartItem> selectedItems = cartService.getCartItemsByUserIdAndProductIds(user.getId(),
						selectedProductIds);
				double shippingFee = selectedItems.isEmpty() ? 0.0 : 6.00;
				double subtotal = selectedItems.stream().mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity())
						.sum();
				double totalPrice = subtotal + shippingFee;

				// Re-populate the missing attributes for the view
				model.addAttribute("cartItems", selectedItems);
				model.addAttribute("subtotal", subtotal);
				model.addAttribute("shippingFee", shippingFee);
				model.addAttribute("totalPrice", totalPrice);
			}

			return "orders/checkout";
		}

		String email = principal.getName();
		User user = userService.getUserByEmail(email);
		int sessionUserId = user.getId();

		orderService.addOrder(sessionUserId, orderDto);

		// Optional: Clear session data after order is successfully placed
		session.removeAttribute("selectedProductIds");

		return "redirect:/?orderPlaced";
	}

	@GetMapping("/order-history")
	public String showOrderHistoryPage(Model model, Principal principal) {
		String email = principal.getName();
		User user = userService.getUserByEmail(email);
		int sessionUserId = user.getId();

		List<OrderItem> orderItems = orderService.getOrderItemsByUserId(sessionUserId);
		model.addAttribute("orderItems", orderItems);

		return "orders/order-history";
	}

}
