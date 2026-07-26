package com.example.cookie.dto;

import java.util.List;

import com.example.cookie.entity.CartItem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateOrderDto {

	@NotBlank(message = "Name is required")
	@Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
	private String shippingName;

	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^(\\+?60|0)[0-9]{8,10}$", message = "Please enter a valid phone number")
	private String shippingPhone;

	@NotBlank(message = "Address is required")
	@Size(max = 255, message = "Address cannot exceed 255 characters")
	private String shippingAddress;

	@NotBlank(message = "Postal code is required")
	@Pattern(regexp = "^[0-9]{5}$", message = "Postal code must be 5 digits")
	private String shippingPostalCode;

	@NotBlank(message = "City is required")
	private String shippingCity;

	@NotBlank(message = "State is required")
	private String shippingState;

	@Size(max = 500, message = "Notes cannot exceed 500 characters")
	private String shippingNotes;

	@NotBlank(message = "Payment method is required")
	private String paymentMethod;

	@NotEmpty(message = "Cart items cannot be null or empty")
	private List<CartItem> cartItems;

	public CreateOrderDto() {

	}

	public String getShippingName() {
		return shippingName;
	}

	public void setShippingName(String shippingName) {
		this.shippingName = shippingName;
	}

	public String getShippingPhone() {
		return shippingPhone;
	}

	public void setShippingPhone(String shippingPhone) {
		this.shippingPhone = shippingPhone;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}

	public String getShippingPostalCode() {
		return shippingPostalCode;
	}

	public void setShippingPostalCode(String shippingPostalCode) {
		this.shippingPostalCode = shippingPostalCode;
	}

	public String getShippingCity() {
		return shippingCity;
	}

	public void setShippingCity(String shippingCity) {
		this.shippingCity = shippingCity;
	}

	public String getShippingState() {
		return shippingState;
	}

	public void setShippingState(String shippingState) {
		this.shippingState = shippingState;
	}

	public String getShippingNotes() {
		return shippingNotes;
	}

	public void setShippingNotes(String shippingNotes) {
		this.shippingNotes = shippingNotes;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public List<CartItem> getCartItems() {
		return cartItems;
	}

	public void setCartItems(List<CartItem> cartItems) {
		this.cartItems = cartItems;
	}

}
