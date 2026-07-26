package com.example.cookie.controller.web;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.cookie.dto.ProductDto;
import com.example.cookie.entity.Comment;
import com.example.cookie.entity.Product;
import com.example.cookie.entity.User;
import com.example.cookie.service.CommentService;
import com.example.cookie.service.ProductService;
import com.example.cookie.service.UserService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;
	private final UserService userService;
	private final CommentService commentService;

	public ProductController(ProductService productService, UserService userService, CommentService commentService) {
		this.productService = productService;
		this.userService = userService;
		this.commentService = commentService;
	}

	@GetMapping({ "", "/" })
	public String index(Model model) {
		List<Product> products = productService.getAllProducts();
		model.addAttribute("products", products);

		return "products/index";
	}

	@GetMapping({ "/admin/index" })
	public String showHomePage(Model model) {
		List<Product> products = productService.getAllProducts();
		model.addAttribute("products", products);

		return "products/admin-index";
	}

	@GetMapping("/{id}")
	public String showDetailsPage(Model model, @PathVariable("id") int productId, Principal principal) {
		String email = principal.getName();
		User managedUser = userService.getUserByEmail(email);

		Product product = productService.getProductById(productId);
		List<Comment> comments = commentService.getCommentsByProduct(product);

		model.addAttribute("loggedInUser", managedUser);
		model.addAttribute("product", product);
		model.addAttribute("comments", comments);

		return "products/details";
	}

	@GetMapping("/create")
	public String showCreatePage(Model model) {
		ProductDto productDto = new ProductDto();
		model.addAttribute("productDto", productDto);

		return "products/create-product";
	}

	@PostMapping("/create")
	public String createProduct(@Valid @ModelAttribute ProductDto productDto, BindingResult result) {
		if (result.hasErrors()) {
			return "products/create-product";
		}

		productService.createProduct(productDto);

		return "redirect:/products";
	}

	@GetMapping("/edit")
	public String showEditPage(Model model, @RequestParam int id) {
		try {
			Product product = productService.getProductById(id);
			model.addAttribute("product", product);

			ProductDto productDto = new ProductDto();
			productDto.setName(product.getName());
			productDto.setPrice(product.getPrice());
			productDto.setDescription(product.getDescription());

			model.addAttribute("productDto", productDto);
		} catch (Exception ex) {
			System.out.println("Exception: " + ex.getMessage());
			return "redirect:/products";
		}
		return "products/edit-product";
	}

	@PostMapping("/edit")
	public String editProduct(Model model, @RequestParam int id, @Valid @ModelAttribute ProductDto productDto,
			BindingResult result) {
		try {
			Product product = productService.getProductById(id);
			model.addAttribute("product", product);

			if (result.hasErrors()) {
				return "products/edit-product";
			}

			productService.updateProduct(id, productDto);

		} catch (Exception ex) {
			System.out.println("Exception: " + ex.getMessage());
		}
		return "redirect:/products";
	}

	@GetMapping("/delete")
	public String deleteProduct(@RequestParam int id) {
		productService.deleteProduct(id);

		return "redirect:/products";
	}
}
