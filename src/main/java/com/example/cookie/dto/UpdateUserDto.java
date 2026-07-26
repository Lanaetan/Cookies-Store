package com.example.cookie.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateUserDto {

	@NotBlank(message = "Username is required")
	@Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
	private String username;

	@NotBlank(message = "Email is required")
	@Email(message = "Please provide a valid email address")
	private String email;

	@Pattern(regexp = "^$|^0[0-9]{9,13}$", message = "Please enter a valid phone number")
	private String phoneNumber;

	private String bio;
	private String origImageFileName;
	private MultipartFile updatedImageFileName;

//	@NotBlank(message = "Role is required")
//	private String role;

	public UpdateUserDto() {

	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public String getOrigImageFileName() {
		return origImageFileName;
	}

	public void setOrigImageFileName(String origImageFileName) {
		this.origImageFileName = origImageFileName;
	}

	public MultipartFile getUpdatedImageFileName() {
		return updatedImageFileName;
	}

	public void setUpdatedImageFileName(MultipartFile updatedImageFileName) {
		this.updatedImageFileName = updatedImageFileName;
	}

//	public String getRole() {
//		return role;
//	}
//
//	public void setRole(String role) {
//		this.role = role;
//	}

}
