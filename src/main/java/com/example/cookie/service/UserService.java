package com.example.cookie.service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.cookie.dto.UpdateUserDto;
import com.example.cookie.entity.User;
import com.example.cookie.exception.EmailAlreadyExistsException;
import com.example.cookie.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {

	private final UserRepository userRepo;

	public UserService(UserRepository userRepo) {
		this.userRepo = userRepo;
	}

	private static final Set<String> DEFAULT_AVATARS = Set.of("bunga-raya.png", "daisies.jpg", "default-avatar.jpg",
			"hydrangeas.jpg", "nature.jpg", "nyanko-sensei.jpg", "space-galaxy.jpg");

	public User getUserById(int userId) {
		return userRepo.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

	public User getUserByEmail(String email) {
		return userRepo.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

	public boolean existsByEmail(String email) {
		return userRepo.existsByEmail(email);
	}

	public UpdateUserDto createInitialUserDtoForUpdate(User user) {
		UpdateUserDto userDto = new UpdateUserDto();
		userDto.setUsername(user.getUsername());
		userDto.setEmail(user.getEmail());
		userDto.setPhoneNumber(user.getPhoneNumber());
		userDto.setBio(user.getBio());
		userDto.setOrigImageFileName(user.getImageFileName());

		return userDto;
	}

	@Transactional
	public User createUser(User user) {
		return userRepo.save(user); // Force default 'customer' role here
	}

	@Transactional
	public void updateUserProfile(int userId, UpdateUserDto userDto) {
		User user = getUserById(userId);

		user.setUsername(userDto.getUsername());
		user.setPhoneNumber(userDto.getPhoneNumber());
		user.setBio(userDto.getBio());

		// check if email is already taken
		if (!user.getEmail().equals(userDto.getEmail())) {
			boolean emailExists = userRepo.existsByEmail(userDto.getEmail());
			if (emailExists) {
				throw new EmailAlreadyExistsException("This email address is already in use");
			}
			user.setEmail(userDto.getEmail());
		}

		try {
			if (!userDto.getUpdatedImageFileName().isEmpty()) {
				String uploadDir = "public/images/users/";
				Path uploadPath = Paths.get(uploadDir);

				// Create the directory if it doesn't exist
				if (!Files.exists(uploadPath)) {
					Files.createDirectories(uploadPath);
				}

				String origImageFileName = userDto.getOrigImageFileName();
				Path oldImagePath = Paths.get(uploadDir + origImageFileName);

				try {
					if (origImageFileName != null && !DEFAULT_AVATARS.contains(origImageFileName)) {
						Files.deleteIfExists(oldImagePath); // Safe deletion check
					}
				} catch (Exception ex) {
					System.out.println("Exception: " + ex.getMessage());
				}

				MultipartFile image = userDto.getUpdatedImageFileName();

				// Generate a clean, sortable timestamp string (e.g., 20260625_143022)
				String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS"));
				String storageFileName = timestamp + "_" + image.getOriginalFilename();

				try (InputStream inputStream = image.getInputStream()) {
					Files.copy(inputStream, Paths.get(uploadDir + storageFileName),
							StandardCopyOption.REPLACE_EXISTING);
				} catch (Exception ex) {
					System.out.println("Exception: " + ex.getMessage());
				}

				user.setImageFileName(storageFileName);
			}

			userRepo.save(user);

		} catch (Exception ex) {
			System.out.println("Exception: " + ex.getMessage());
		}
	}

}
