package com.example.cookie.controller.web;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.cookie.dto.UpdateUserDto;
import com.example.cookie.entity.User;
import com.example.cookie.exception.EmailAlreadyExistsException;
import com.example.cookie.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/users")
public class UserController {

	private final UserService userService;

	UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/profile")
	public String showProfilePage(Model model, Principal principal) {
		String email = principal.getName();
		User user = userService.getUserByEmail(email);

		model.addAttribute("user", user);

		return "users/profile";
	}

	@GetMapping("/edit")
	public String showEditProfilePage(Model model, Principal principal) {
		String email = principal.getName();
		User user = userService.getUserByEmail(email);

		UpdateUserDto userDto = userService.createInitialUserDtoForUpdate(user);
		model.addAttribute("userDto", userDto);

		return "users/edit-profile";
	}

	@PostMapping("/edit")
	public String updateProfile(@Valid @ModelAttribute("userDto") UpdateUserDto userDto, BindingResult bindingResult,
			HttpSession session, Principal principal, Model model) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("userDto", userDto);

			return "users/edit-profile";
		}

		String email = principal.getName();
		User user = userService.getUserByEmail(email);
		int loggedInUserId = user.getId();

		try {
			userService.updateUserProfile(loggedInUserId, userDto);
		} catch (EmailAlreadyExistsException ex) {
			model.addAttribute("userDto", userDto);
			model.addAttribute("emailError", ex.getMessage());

			return "users/edit-profile";
		}

		return "redirect:/users/profile?updateUserSuccess";
	}

}
