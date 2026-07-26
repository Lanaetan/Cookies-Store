package com.example.cookie.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.cookie.dto.SignupUserDto;
import com.example.cookie.entity.User;
import com.example.cookie.exception.EmailAlreadyExistsException;
import com.example.cookie.repository.UserRepository;

@Service
public class AuthService {

	private final UserRepository userRepo;
	private final UserService userService;
	private final PasswordEncoder passwordEncoder;

	public AuthService(UserRepository userRepo, UserService userService, PasswordEncoder passwordEncoder) {
		this.userRepo = userRepo;
		this.userService = userService;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * Authenticates a user by email and plain-text password. 
	 * Compares the raw password with the hashed password from the DB.
	 */
	public User authenticate(String email, String password) {
		User user = userRepo.findByEmail(email)
				.orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

		// Plain text check (Note: In production, use PasswordEncoder)
		if (!passwordEncoder.matches(password, user.getPassword())) {
			throw new BadCredentialsException("Invalid email or password");
		}

		return user;
	}

	@Transactional
	public User registerUser(SignupUserDto userDto) {
		// Check if email already exists
		if (userService.existsByEmail(userDto.getEmail())) {
			System.out.println("email is already taken");
			throw new EmailAlreadyExistsException("Email is already taken");
		}

		// Prepare user entity
		User newUser = new User();
		newUser.setUsername(userDto.getUsername());
		newUser.setEmail(userDto.getEmail());
		newUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
		// user.setRole(userDto.getRole());
		
		System.out.println("created new user");

		// Delegate creation to UserService
		return userService.createUser(newUser);
	}
	
	@Transactional
	public void resetPasswordByEmail(String email, String newPassword) {
	    User user = userService.getUserByEmail(email);

	    String hashedPassword = passwordEncoder.encode(newPassword);
	    user.setPassword(hashedPassword);

	    userService.createUser(user); // or userRepo.save(user)
	}

}
