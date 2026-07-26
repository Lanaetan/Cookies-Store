package com.example.cookie.service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.cookie.dto.ProductDto;
import com.example.cookie.entity.Product;
import com.example.cookie.repository.ProductRepository;

@Service
public class ProductService {
	private final ProductRepository productRepo;

	public ProductService(ProductRepository productRepo) {
		this.productRepo = productRepo;
	}

	public List<Product> getAllProducts() {
		return productRepo.findAllByOrderByNameAsc();
	}

	public Product getProductById(int productId) {
		return productRepo.findById(productId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
	}

	public List<Product> searchProducts(String keyword) {
		if (keyword != null && !keyword.trim().isEmpty()) {
			return productRepo.findByNameContainingIgnoreCase(keyword);
		}
		return List.of();
	}

	public void createProduct(ProductDto productDto) {
		MultipartFile image = productDto.getImageFileName();
		String storageFileName = image.getOriginalFilename();

		try {
			String uploadDir = "public/images/";
			Path uploadPath = Paths.get(uploadDir);

			// if path doesn't exist, create one
			if (!Files.exists(uploadPath)) {
				Files.createDirectories(uploadPath);
			}

			try (InputStream inputStream = image.getInputStream()) {
				Files.copy(inputStream, Paths.get(uploadDir + storageFileName), StandardCopyOption.REPLACE_EXISTING);
			}

			Product product = new Product();
			product.setName(productDto.getName());
			product.setDescription(productDto.getDescription());
			product.setPrice(productDto.getPrice());
			product.setImageFileName(storageFileName);

			productRepo.save(product);

		} catch (Exception ex) {
			System.out.println("Exception: " + ex.getMessage());
		}
	}

	public void updateProduct(int productId, ProductDto productDto) {
		Product product = productRepo.findById(productId).get();

		if (!productDto.getImageFileName().isEmpty()) {
			String uploadDir = "public/images/";
			Path oldImagePath = Paths.get(uploadDir + product.getImageFileName());

			try {
				Files.delete(oldImagePath);
			} catch (Exception ex) {
				System.out.println("Exception: " + ex.getMessage());
			}

			MultipartFile image = productDto.getImageFileName();
			Date createdAt = new Date();
			String storageFileName = createdAt.getTime() + image.getOriginalFilename();

			try (InputStream inputStream = image.getInputStream()) {
				Files.copy(inputStream, Paths.get(uploadDir + storageFileName), StandardCopyOption.REPLACE_EXISTING);
			} catch (Exception ex) {
				System.out.println("Exception: " + ex.getMessage());
			}

			product.setImageFileName(storageFileName);
		}

		product.setName(productDto.getName());
		product.setDescription(productDto.getDescription());
		product.setPrice(productDto.getPrice());

		productRepo.save(product);
	}

	public void deleteProduct(int productId) {
		try {
			Product product = productRepo.findById(productId).get();
			Path imagePath = Paths.get("public/images/" + product.getImageFileName());

			try {
				Files.delete(imagePath);
			} catch (Exception ex) {
				System.out.println("Exception: " + ex.getMessage());
			}
			productRepo.delete(product);

		} catch (Exception ex) {
			System.out.println("Exception: " + ex.getMessage());
		}
	}
}
